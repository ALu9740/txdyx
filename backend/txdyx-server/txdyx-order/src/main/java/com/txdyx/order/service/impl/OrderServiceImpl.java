package com.txdyx.order.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.txdyx.common.constant.CacheConstants;
import com.txdyx.common.core.PageResult;
import com.txdyx.common.exception.BusinessException;
import com.txdyx.common.util.CacheService;
import com.txdyx.common.util.MinioUtils;
import com.txdyx.dict.entity.Station;
import com.txdyx.dict.mapper.StationMapper;
import com.txdyx.dict.service.DormService;
import com.txdyx.order.dto.AdminOrderPageDTO;
import com.txdyx.order.dto.MyOrderPageDTO;
import com.txdyx.order.dto.OrderCancelDTO;
import com.txdyx.order.dto.OrderCreateDTO;
import com.txdyx.order.dto.OrderPhotoDTO;
import com.txdyx.order.entity.OrderPhoto;
import com.txdyx.order.entity.Orders;
import com.txdyx.order.enums.OrderErrorCode;
import com.txdyx.order.enums.OrderPhotoTypeEnum;
import com.txdyx.order.enums.OrderStatusEnum;
import com.txdyx.order.mapper.OrderPhotoMapper;
import com.txdyx.order.mapper.OrderSupportMapper;
import com.txdyx.order.mapper.OrdersMapper;
import com.txdyx.order.mq.OrderDelayProducer;
import com.txdyx.order.service.OrderService;
import com.txdyx.order.vo.*;
import com.txdyx.rider.entity.Rider;
import com.txdyx.rider.mapper.RiderMapper;
import com.txdyx.user.mapper.UserMapper;
import com.txdyx.wallet.enums.PayChannelEnum;
import com.txdyx.wallet.enums.TransactionTypeEnum;
import com.txdyx.wallet.service.WalletService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

/**
 * 订单 服务实现
 *
 * @author Alu
 * @date 2026-10-17
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    /**
     * 待支付超时分钟数
     */
    private static final int UNPAID_TIMEOUT_MINUTES = 15;

    /**
     * 送达后发单人确认窗口（小时），超时自动完成
     */
    private static final int CONFIRM_TIMEOUT_HOURS = 24;

    /**
     * 骑手放弃扣减信用分
     */
    private static final int ABANDON_CREDIT_COST = 2;

    /**
     * 非终态集合（管理员可强制取消的范围）
     */
    private static final Set<Integer> ACTIVE_STATUSES = Set.of(0, 1, 2, 3, 4);

    private final OrdersMapper ordersMapper;
    private final OrderPhotoMapper orderPhotoMapper;
    private final OrderSupportMapper orderSupportMapper;
    private final StationMapper stationMapper;
    private final RiderMapper riderMapper;
    private final UserMapper userMapper;
    private final DormService dormService;
    private final WalletService walletService;
    private final MinioUtils minioUtils;
    private final CacheService cacheService;
    private final OrderDelayProducer orderDelayProducer;


    @Override
    public String create(OrderCreateDTO orderCreateDTO) {
        // 当前登录用户ID
        Long userId = StpUtil.getLoginIdAsLong();
        // 驿站必须存在且启用
        Station station = stationMapper.selectById(orderCreateDTO.getStationId());
        if (station == null || station.getStatus() != 0) {
            throw new BusinessException(OrderErrorCode.STATION_INVALID);
        }
        // 宿舍必须存在，同时生成地址快照
        String roomPath = dormService.getRoomPath(orderCreateDTO.getDormRoomId());
        if (roomPath == null) {
            throw new BusinessException(OrderErrorCode.ROOM_INVALID);
        }
        if (orderCreateDTO.getExpectTime() != null && orderCreateDTO.getExpectTime().isBefore(LocalDateTime.now())) {
            throw new BusinessException(OrderErrorCode.EXPECT_TIME_INVALID);
        }
        // 创建订单
        Orders order = new Orders();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setStationId(orderCreateDTO.getStationId());
        order.setPickupCode(orderCreateDTO.getPickupCode());
        order.setExpressDesc(orderCreateDTO.getExpressDesc());
        order.setDormRoomId(orderCreateDTO.getDormRoomId());
        order.setDeliveryAddress(roomPath);
        order.setBounty(orderCreateDTO.getBounty());
        order.setExpectTime(orderCreateDTO.getExpectTime());
        order.setStatus(OrderStatusEnum.PENDING_PAY.getCode());
        order.setIsAutoDispatch(0);
        ordersMapper.insert(order);
        // 下单成功即投递 15 分钟延迟取消消息（MQ 开关关闭或发送失败均自动降级，不影响下单主流程）
        orderDelayProducer.sendCancelDelay(order.getOrderNo());
        return order.getOrderNo();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void pay(String orderNo) {
        // 当前登录用户ID
        Long userId = StpUtil.getLoginIdAsLong();
        // 订单必须存在且待支付
        Orders order = requireByNo(orderNo);
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException(OrderErrorCode.NO_PERMISSION);
        }
        if (!OrderStatusEnum.PENDING_PAY.getCode().equals(order.getStatus())) {
            throw new BusinessException(OrderErrorCode.ORDER_STATUS_ERROR);
        }
        // 条件更新防重复支付，rows=0 说明并发下已被处理
        int rows = ordersMapper.update(null, Wrappers.<Orders>lambdaUpdate()
                .set(Orders::getStatus, OrderStatusEnum.PENDING_ACCEPT.getCode())
                .set(Orders::getPayTime, LocalDateTime.now())
                .eq(Orders::getId, order.getId())
                .eq(Orders::getStatus, OrderStatusEnum.PENDING_PAY.getCode()));
        if (rows == 0) {
            throw new BusinessException(OrderErrorCode.ORDER_STATUS_ERROR);
        }
        // 钱包扣款，余额不足抛 5002 整体回滚
        walletService.changeBalance(userId, TransactionTypeEnum.PAY,
                order.getBounty().negate(), orderNo, PayChannelEnum.MOCK,
                "支付订单赏金 " + orderNo);
        // 发单人累计下单数 +1
        userMapper.update(null, Wrappers.<com.txdyx.user.entity.User>lambdaUpdate()
                .setSql("order_count = order_count + 1")
                .eq(com.txdyx.user.entity.User::getId, userId));
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(String orderNo, OrderCancelDTO orderCancelDTO) {
        // 当前登录用户ID
        Long userId = StpUtil.getLoginIdAsLong();
        // 订单必须存在且待支付或待接单
        Orders order = requireByNo(orderNo);
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException(OrderErrorCode.NO_PERMISSION);
        }
        // 待支付：直接取消；待接单：退款取消；其余状态拒绝
        Integer status = order.getStatus();
        if (OrderStatusEnum.PENDING_PAY.getCode().equals(status)) {
            ordersMapper.update(null, Wrappers.<Orders>lambdaUpdate()
                    .set(Orders::getStatus, OrderStatusEnum.CANCELLED.getCode())
                    .set(Orders::getCancelTime, LocalDateTime.now())
                    .set(Orders::getCancelReason, StrUtil.blankToDefault(orderCancelDTO.getReason(), "发单人主动取消"))
                    .eq(Orders::getId, order.getId())
                    .eq(Orders::getStatus, OrderStatusEnum.PENDING_PAY.getCode()));
            return;
        }
        if (OrderStatusEnum.PENDING_ACCEPT.getCode().equals(status)) {
            int rows = ordersMapper.update(null, Wrappers.<Orders>lambdaUpdate()
                    .set(Orders::getStatus, OrderStatusEnum.CANCELLED.getCode())
                    .set(Orders::getCancelTime, LocalDateTime.now())
                    .set(Orders::getCancelReason, StrUtil.blankToDefault(orderCancelDTO.getReason(), "发单人主动取消"))
                    .eq(Orders::getId, order.getId())
                    .eq(Orders::getStatus, OrderStatusEnum.PENDING_ACCEPT.getCode()));
            if (rows == 0) {
                // 骑手刚好接走了，提示状态变化
                throw new BusinessException(OrderErrorCode.ORDER_STATUS_ERROR);
            }
            walletService.changeBalance(userId, TransactionTypeEnum.REFUND,
                    order.getBounty(), orderNo, PayChannelEnum.MOCK,
                    "订单取消退款 " + orderNo);
            return;
        }
        throw new BusinessException(OrderErrorCode.ORDER_STATUS_ERROR);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adminCancel(String orderNo, OrderCancelDTO orderCancelDTO) {
        Orders order = requireByNo(orderNo);
        if (!ACTIVE_STATUSES.contains(order.getStatus())) {
            throw new BusinessException(OrderErrorCode.ORDER_STATUS_ERROR);
        }
        String reason = StrUtil.blankToDefault(orderCancelDTO.getReason(), "管理员强制取消");
        int rows = ordersMapper.update(null, Wrappers.<Orders>lambdaUpdate()
                .set(Orders::getStatus, OrderStatusEnum.CANCELLED.getCode())
                .set(Orders::getCancelTime, LocalDateTime.now())
                .set(Orders::getCancelReason, reason)
                .eq(Orders::getId, order.getId())
                .in(Orders::getStatus, ACTIVE_STATUSES));
        if (rows == 0) {
            throw new BusinessException(OrderErrorCode.ORDER_STATUS_ERROR);
        }
        // 已支付（status>=1 时必然已支付）则退款给发单人
        if (order.getStatus() > OrderStatusEnum.PENDING_PAY.getCode()) {
            walletService.changeBalance(order.getUserId(), TransactionTypeEnum.REFUND,
                    order.getBounty(), orderNo, PayChannelEnum.MOCK,
                    "管理员取消订单退款 " + orderNo);
        }
    }


    @Override
    public PageResult<OrderPoolVO> pool(MyOrderPageDTO myOrderPageDTO) {
        // 当前登录用户ID
        Long userId = StpUtil.getLoginIdAsLong();
        // 校验骑手是否存在
        requireValidRider(userId);
        // 初始化分页参数
        Page<OrderPoolVO> page = new Page<>(myOrderPageDTO.getPageNum(), myOrderPageDTO.getPageSize());
        // 查询接单大厅
        IPage<OrderPoolVO> result = orderSupportMapper.selectPool(page);
        return PageResult.of(result.getTotal(), result.getCurrent(), result.getSize(), result.getRecords());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void accept(String orderNo) {
        // 当前登录用户ID
        Long riderUserId = StpUtil.getLoginIdAsLong();
        // 校验骑手是否存在
        requireValidRider(riderUserId);
        // 校验订单是否存在
        Orders order = requireByNo(orderNo);
        // 不能接自己的单
        if (order.getUserId().equals(riderUserId)) {
            throw new BusinessException(OrderErrorCode.NO_PERMISSION);
        }
        // 抢单核心：条件更新，rows=0 即已被抢
        int rows = ordersMapper.update(null, Wrappers.<Orders>lambdaUpdate()
                .set(Orders::getStatus, OrderStatusEnum.ACCEPTED.getCode())
                .set(Orders::getRiderId, riderUserId)
                .set(Orders::getAcceptTime, LocalDateTime.now())
                .eq(Orders::getId, order.getId())
                .eq(Orders::getStatus, OrderStatusEnum.PENDING_ACCEPT.getCode()));
        if (rows == 0) {
            throw new BusinessException(OrderErrorCode.ALREADY_TAKEN);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void abandon(String orderNo) {
        // 当前登录用户ID
        Long riderUserId = StpUtil.getLoginIdAsLong();
        // 校验骑手是否存在
        requireValidRider(riderUserId);
        // 校验订单是否存在
        Orders order = requireByNo(orderNo);
        requireOrderRider(order, riderUserId);
        int rows = ordersMapper.update(null, Wrappers.<Orders>lambdaUpdate()
                .set(Orders::getStatus, OrderStatusEnum.PENDING_ACCEPT.getCode())
                .set(Orders::getRiderId, null)
                .set(Orders::getAcceptTime, null)
                .eq(Orders::getId, order.getId())
                .eq(Orders::getStatus, OrderStatusEnum.ACCEPTED.getCode())
                .eq(Orders::getRiderId, riderUserId));
        if (rows == 0) {
            throw new BusinessException(OrderErrorCode.ORDER_STATUS_ERROR);
        }
        // 扣信用分，GREATEST 兜底不为负
        riderMapper.update(null, Wrappers.<Rider>lambdaUpdate()
                .setSql("credit_score = GREATEST(0, credit_score - " + ABANDON_CREDIT_COST + ")")
                .eq(Rider::getUserId, riderUserId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void pickup(String orderNo, OrderPhotoDTO orderPhotoDTO) {
        // 当前登录用户ID
        Long riderUserId = StpUtil.getLoginIdAsLong();
        // 校验骑手是否存在
        requireValidRider(riderUserId);
        // 校验订单是否存在
        Orders order = requireByNo(orderNo);
        requireOrderRider(order, riderUserId);
        int rows = ordersMapper.update(null, Wrappers.<Orders>lambdaUpdate()
                .set(Orders::getStatus, OrderStatusEnum.DELIVERING.getCode())
                .set(Orders::getPickupTime, LocalDateTime.now())
                .eq(Orders::getId, order.getId())
                .eq(Orders::getStatus, OrderStatusEnum.ACCEPTED.getCode())
                .eq(Orders::getRiderId, riderUserId));
        if (rows == 0) {
            throw new BusinessException(OrderErrorCode.ORDER_STATUS_ERROR);
        }
        insertPhoto(order.getId(), orderPhotoDTO.getUrl(), OrderPhotoTypeEnum.PICKUP.getType());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deliver(String orderNo, OrderPhotoDTO orderPhotoDTO) {
        // 当前登录用户ID
        Long riderUserId = StpUtil.getLoginIdAsLong();
        // 校验骑手是否存在
        requireValidRider(riderUserId);
        // 校验订单是否存在
        Orders order = requireByNo(orderNo);
        // 校验订单是否为当前登录用户接单
        requireOrderRider(order, riderUserId);
        int rows = ordersMapper.update(null, Wrappers.<Orders>lambdaUpdate()
                .set(Orders::getStatus, OrderStatusEnum.DELIVERED.getCode())
                .set(Orders::getDeliverTime, LocalDateTime.now())
                .eq(Orders::getId, order.getId())
                .eq(Orders::getStatus, OrderStatusEnum.DELIVERING.getCode())
                .eq(Orders::getRiderId, riderUserId));
        if (rows == 0) {
            throw new BusinessException(OrderErrorCode.ORDER_STATUS_ERROR);
        }
        insertPhoto(order.getId(), orderPhotoDTO.getUrl(), OrderPhotoTypeEnum.DELIVERY.getType());
        // 送达即投递 24 小时延迟完成消息（超时未确认由 MQ 精确触发自动完成）
        orderDelayProducer.sendCompleteDelay(orderNo);
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirm(String orderNo) {
        // 当前登录用户ID
        Long userId = StpUtil.getLoginIdAsLong();
        // 校验订单是否存在
        Orders order = requireByNo(orderNo);
        // 发单人确认
        boolean isOwner = order.getUserId().equals(userId);
        if (!isOwner) {
            throw new BusinessException(OrderErrorCode.NO_PERMISSION);
        }
        settleComplete(order);
    }

    /**
     * 完成结算：4→5 + RELEASE 给骑手 + 骑手接单数 +1
     * confirm 与定时自动完成共用
     */
    private void settleComplete(Orders order) {
        int rows = ordersMapper.update(null, Wrappers.<Orders>lambdaUpdate()
                .set(Orders::getStatus, OrderStatusEnum.COMPLETED.getCode())
                .set(Orders::getCompleteTime, LocalDateTime.now())
                .eq(Orders::getId, order.getId())
                .eq(Orders::getStatus, OrderStatusEnum.DELIVERED.getCode()));
        if (rows == 0) {
            throw new BusinessException(OrderErrorCode.ORDER_STATUS_ERROR);
        }
        // 赏金释放给骑手（rider_id 存的是 user.id）
        walletService.changeBalance(order.getRiderId(), TransactionTypeEnum.RELEASE,
                order.getBounty(), order.getOrderNo(), PayChannelEnum.MOCK,
                "订单完成释放赏金 " + order.getOrderNo());
        // 骑手累计接单数 +1（按 user_id 定位）
        riderMapper.update(null, Wrappers.<Rider>lambdaUpdate()
                .setSql("accept_count = accept_count + 1")
                .eq(Rider::getUserId, order.getRiderId()));
    }


    @Override
    public PageResult<MyOrderVO> myOrders(MyOrderPageDTO myOrderPageDTO) {
        // 当前登录用户ID
        Long userId = StpUtil.getLoginIdAsLong();
        // 初始化分页参数
        Page<MyOrderVO> page = new Page<>(myOrderPageDTO.getPageNum(), myOrderPageDTO.getPageSize());
        // 查询订单
        IPage<MyOrderVO> result = orderSupportMapper.selectUserOrders(page, userId, myOrderPageDTO.getStatus());
        result.getRecords().forEach(vo -> vo.setStatusName(OrderStatusEnum.nameOf(vo.getStatus())));
        return PageResult.of(result.getTotal(), result.getCurrent(), result.getSize(), result.getRecords());
    }

    @Override
    public PageResult<MyOrderVO> riderOrders(MyOrderPageDTO myOrderPageDTO) {
        // 当前登录用户ID
        Long riderUserId = StpUtil.getLoginIdAsLong();
        // 校验骑手是否存在
        requireValidRider(riderUserId);
        // 初始化分页参数
        Page<MyOrderVO> page = new Page<>(myOrderPageDTO.getPageNum(), myOrderPageDTO.getPageSize());
        // 查询订单
        IPage<MyOrderVO> result = orderSupportMapper.selectRiderOrders(page, riderUserId, myOrderPageDTO.getStatus());
        result.getRecords().forEach(vo -> vo.setStatusName(OrderStatusEnum.nameOf(vo.getStatus())));
        return PageResult.of(result.getTotal(), result.getCurrent(), result.getSize(), result.getRecords());
    }

    @Override
    public OrderDetailVO detail(String orderNo) {
        // 当前登录用户ID
        Long userId = StpUtil.getLoginIdAsLong();
        // 校验订单是否存在
        OrderDetailVO vo = orderSupportMapper.selectDetail(orderNo);
        if (vo == null) {
            throw new BusinessException(OrderErrorCode.ORDER_NOT_FOUND);
        }
        vo.setStatusName(OrderStatusEnum.nameOf(vo.getStatus()));
        // 身份裁剪：只有发单人/接单骑手可见
        boolean isOwner = userId.equals(vo.getOwnerUserId());
        boolean isOrderRider = userId.equals(vo.getOrderRiderId());
        if (!isOwner && !isOrderRider) {
            throw new BusinessException(OrderErrorCode.NO_PERMISSION);
        }
        fillPhotos(vo);
        return vo;
    }

    @Override
    public OrderDetailVO adminDetail(String orderNo) {
        // 管理端不做身份裁剪，联表结果直接返回
        OrderDetailVO vo = orderSupportMapper.selectDetail(orderNo);
        if (vo == null) {
            throw new BusinessException(OrderErrorCode.ORDER_NOT_FOUND);
        }
        vo.setStatusName(OrderStatusEnum.nameOf(vo.getStatus()));
        fillPhotos(vo);
        return vo;
    }

    @Override
    public OrderUploadVO uploadPhoto(MultipartFile file) {
        // 上传文件到 MinIO
        String objectName = minioUtils.upload(file, "order");
        OrderUploadVO vo = new OrderUploadVO();
        vo.setObjectName(objectName);
        vo.setPreviewUrl(minioUtils.getPreviewUrl(objectName));
        return vo;
    }


    @Override
    public PageResult<AdminOrderVO> adminPage(AdminOrderPageDTO adminOrderPageDTO) {
        // 初始化分页参数
        Page<AdminOrderVO> page = new Page<>(adminOrderPageDTO.getPageNum(), adminOrderPageDTO.getPageSize());
        // 查询订单
        IPage<AdminOrderVO> result = orderSupportMapper.selectAdminPage(page, adminOrderPageDTO.getKeyword(), adminOrderPageDTO.getStatus());
        result.getRecords().forEach(vo -> vo.setStatusName(OrderStatusEnum.nameOf(vo.getStatus())));
        return PageResult.of(result.getTotal(), result.getCurrent(), result.getSize(), result.getRecords());
    }

    @Override
    public OrderStatsVO stats() {
        OrderStatsVO vo = new OrderStatsVO();
        vo.setTodayOrders(countTodayCreated());
        vo.setPendingPay(countStatus(OrderStatusEnum.PENDING_PAY.getCode()));
        vo.setPendingAccept(countStatus(OrderStatusEnum.PENDING_ACCEPT.getCode()));
        vo.setProcessing(countStatus(OrderStatusEnum.ACCEPTED.getCode())
                + countStatus(OrderStatusEnum.DELIVERING.getCode())
                + countStatus(OrderStatusEnum.DELIVERED.getCode()));
        vo.setTodayCompleted(countTodayCompleted());
        vo.setTodayAmount(orderSupportMapper.selectTodayAmount());
        return vo;
    }


    @Override
    public int cancelTimeoutUnpaid() {
        LocalDateTime deadline = LocalDateTime.now().minusMinutes(UNPAID_TIMEOUT_MINUTES);
        return ordersMapper.update(null, Wrappers.<Orders>lambdaUpdate()
                .set(Orders::getStatus, OrderStatusEnum.CANCELLED.getCode())
                .set(Orders::getCancelTime, LocalDateTime.now())
                .set(Orders::getCancelReason, "超时未支付，系统自动取消")
                .eq(Orders::getStatus, OrderStatusEnum.PENDING_PAY.getCode())
                .lt(Orders::getCreatedAt, deadline));
    }

    @Override
    public List<Orders> findTimeoutDelivered() {
        LocalDateTime deadline = LocalDateTime.now().minusHours(CONFIRM_TIMEOUT_HOURS);
        return ordersMapper.selectList(Wrappers.<Orders>lambdaQuery()
                .eq(Orders::getStatus, OrderStatusEnum.DELIVERED.getCode())
                .lt(Orders::getDeliverTime, deadline)
                .last("LIMIT 100"));
    }

    @Override
    public boolean cancelExpiredByNo(String orderNo) {
        // MQ 消息 TTL 已保证 15 分钟时延，无需重复校验创建时间；
        // 条件更新幂等：rows=0 即订单已支付/已取消，消费端据此跳过
        int rows = ordersMapper.update(null, Wrappers.<Orders>lambdaUpdate()
                .set(Orders::getStatus, OrderStatusEnum.CANCELLED.getCode())
                .set(Orders::getCancelTime, LocalDateTime.now())
                .set(Orders::getCancelReason, "超时未支付，系统自动取消")
                .eq(Orders::getOrderNo, orderNo)
                .eq(Orders::getStatus, OrderStatusEnum.PENDING_PAY.getCode()));
        return rows > 0;
    }

    @Override
    public Orders getByOrderNo(String orderNo) {
        return ordersMapper.selectOne(Wrappers.<Orders>lambdaQuery()
                .eq(Orders::getOrderNo, orderNo));
    }

    @Override
    public DashboardStatsVO dashboardStats() {
        // 30s 短 TTL + 互斥重建：聚合查询 6 条 SQL，管理端高频刷新，收益最大
        return cacheService.getOrLoad(CacheConstants.DASHBOARD_STATS, CacheConstants.DASHBOARD_TTL, () -> {
            DashboardStatsVO vo = new DashboardStatsVO();
            // 近 7 日骨架
            Map<String, DashboardStatsVO.TrendItem> trendMap = new LinkedHashMap<>();
            for (int i = 6; i >= 0; i--) {
                DashboardStatsVO.TrendItem item = new DashboardStatsVO.TrendItem();
                item.setDate(DateUtil.format(DateUtil.offsetDay(new Date(), -i), "MM-dd"));
                item.setCreated(0L);
                item.setCompleted(0L);
                item.setAmount(BigDecimal.ZERO);
                trendMap.put(item.getDate(), item);
            }
            // 填充新增订单数
            for (DashboardStatsVO.TrendItem item : orderSupportMapper.selectTrendCreated()) {
                DashboardStatsVO.TrendItem target = trendMap.get(item.getDate());
                if (target != null) {
                    target.setCreated(item.getCreated());
                }
            }
            // 填充完成订单数与成交额
            for (DashboardStatsVO.TrendItem item : orderSupportMapper.selectTrendCompleted()) {
                DashboardStatsVO.TrendItem target = trendMap.get(item.getDate());
                if (target != null) {
                    target.setCompleted(item.getCompleted());
                    target.setAmount(item.getAmount());
                }
            }
            vo.setTrend(new ArrayList<>(trendMap.values()));

            // 状态分布：数据库只给 status，名称由枚举翻译（缓存值必须可变集合）
            vo.setStatusDistribution(new ArrayList<>(orderSupportMapper.selectStatusCounts().stream()
                    .peek(sc -> sc.setStatusName(OrderStatusEnum.nameOf(sc.getStatus())))
                    .toList()));
            vo.setStationRank(orderSupportMapper.selectStationRank());
            vo.setRiderRank(orderSupportMapper.selectRiderRank());
            return vo;
        });
    }

    /**
     * 定时任务经 TransactionTemplate
     */
    @Override
    public void settleCompletePublic(Orders order) {
        settleComplete(order);
    }

    /**
     * 校验订单是否存在
     */
    private Orders requireByNo(String orderNo) {
        Orders order = ordersMapper.selectOne(Wrappers.<Orders>lambdaQuery()
                .eq(Orders::getOrderNo, orderNo));
        if (order == null) {
            throw new BusinessException(OrderErrorCode.ORDER_NOT_FOUND);
        }
        return order;
    }

    /**
     * 骑手有效性：存在 + 审核通过 + 未禁用
     */
    private void requireValidRider(Long userId) {
        Rider rider = riderMapper.selectOne(Wrappers.<Rider>lambdaQuery()
                .eq(Rider::getUserId, userId));
        if (rider == null || rider.getAuditStatus() != 1 || rider.getStatus() != 0) {
            throw new BusinessException(OrderErrorCode.NOT_VALID_RIDER);
        }
    }

    /**
     * 校验订单是否为当前登录用户接单
     */
    private void requireOrderRider(Orders order, Long userId) {
        if (!userId.equals(order.getRiderId())) {
            throw new BusinessException(OrderErrorCode.NO_PERMISSION);
        }
    }

    /**
     * 插入订单照片
     */
    private void insertPhoto(Long orderId, String objectName, Integer type) {
        OrderPhoto photo = new OrderPhoto();
        photo.setOrderId(orderId);
        photo.setUrl(objectName);
        photo.setType(type);
        orderPhotoMapper.insert(photo);
    }

    /**
     * 统计指定状态订单数量
     */
    private Long countStatus(Integer status) {
        return ordersMapper.selectCount(Wrappers.<Orders>lambdaQuery().eq(Orders::getStatus, status));
    }

    /**
     * 统计今日创建订单数量
     */
    private Long countTodayCreated() {
        return ordersMapper.selectCount(Wrappers.<Orders>lambdaQuery()
                .ge(Orders::getCreatedAt, LocalDateTime.now().toLocalDate().atStartOfDay()));
    }

    /**
     * 统计今日完成订单数量
     */
    private Long countTodayCompleted() {
        return ordersMapper.selectCount(Wrappers.<Orders>lambdaQuery()
                .eq(Orders::getStatus, OrderStatusEnum.COMPLETED.getCode())
                .ge(Orders::getCompleteTime, LocalDateTime.now().toLocalDate().atStartOfDay()));
    }

    /**
     * 订单号：TX + 日期时间 + 4 位随机，可读性好且全局唯一（uk_order_no 兜底）
     */
    private String generateOrderNo() {
        return "TX" + DateUtil.format(new Date(), "yyyyMMddHHmmss") + RandomUtil.randomNumbers(4);
    }

    /**
     * 照片加载与 objectName -> 预览 URL 转换（detail / adminDetail 共用）
     */
    private void fillPhotos(OrderDetailVO vo) {
        List<OrderPhoto> photos = orderPhotoMapper.selectList(Wrappers.<OrderPhoto>lambdaQuery()
                .eq(OrderPhoto::getOrderId, vo.getId())
                .orderByAsc(OrderPhoto::getId));
        vo.setPhotos(photos.stream().map(p -> {
            OrderDetailVO.PhotoItem item = new OrderDetailVO.PhotoItem();
            item.setUrl(minioUtils.getPreviewUrl(p.getUrl()));
            item.setType(p.getType());
            return item;
        }).toList());
    }
}