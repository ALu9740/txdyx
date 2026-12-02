package com.txdyx.order.service;

import com.txdyx.common.core.PageResult;
import com.txdyx.order.dto.AdminOrderPageDTO;
import com.txdyx.order.dto.MyOrderPageDTO;
import com.txdyx.order.dto.OrderCancelDTO;
import com.txdyx.order.dto.OrderCreateDTO;
import com.txdyx.order.dto.OrderPhotoDTO;
import com.txdyx.order.entity.Orders;
import com.txdyx.order.vo.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 订单 服务接口
 *
 * @author Alu
 * @date 2026-10-17
 */
public interface OrderService {

    /**
     * 创建订单（status=0 待支付），返回订单号
     *
     * @param orderCreateDTO 订单创建参数
     * @return 订单号
     */
    String create(OrderCreateDTO orderCreateDTO);

    /**
     * 支付：PAY 扣款 + 0→1 待接单 + user.order_count+1
     *
     * @param orderNo 订单号
     */
    void pay(String orderNo);

    /**
     * 发单人取消：0 直接取消；1 退款取消
     *
     * @param orderNo 订单号
     * @param orderCancelDTO 订单取消参数
     */
    void cancel(String orderNo, OrderCancelDTO orderCancelDTO);

    /**
     * 接单大厅分页（status=1，无取件码）
     *
     * @param myOrderPageDTO 分页参数
     * @return 接单大厅 VO 分页结果集
     */
    PageResult<OrderPoolVO> pool(MyOrderPageDTO myOrderPageDTO);

    /**
     * 骑手接单：条件更新防并发抢单
     *
     * @param orderNo 订单号
     */
    void accept(String orderNo);

    /**
     * 骑手放弃：2→1 回池，扣信用分 2
     *
     * @param orderNo 订单号
     */
    void abandon(String orderNo);

    /**
     * 上传取件照：插照片 + 2→3
     *
     * @param orderNo 订单号
     * @param orderPhotoDTO 订单照片参数
     */
    void pickup(String orderNo, OrderPhotoDTO orderPhotoDTO);

    /**
     * 上传送达照：插照片 + 3→4
     *
     * @param orderNo 订单号
     * @param orderPhotoDTO 订单照片参数
     */
    void deliver(String orderNo, OrderPhotoDTO orderPhotoDTO);

    /**
     * 发单人确认完成：4→5 + RELEASE 给骑手 + 骑手 accept_count+1
     *
     * @param orderNo 订单号
     */
    void confirm(String orderNo);

    /**
     * 我的订单（发单人视角）
     *
     * @param myOrderPageDTO 分页参数
     * @return 发单人订单 VO 分页结果集
     */
    PageResult<MyOrderVO> myOrders(MyOrderPageDTO myOrderPageDTO);

    /**
     * 我的接单（骑手视角）
     *
     * @param myOrderPageDTO 分页参数
     * @return 骑手接单 VO 分页结果集
     */
    PageResult<MyOrderVO> riderOrders(MyOrderPageDTO myOrderPageDTO);

    /**
     * 订单详情（按身份裁剪取件码/照片）
     *
     * @param orderNo 订单号
     * @return 订单详情 VO
     */
    OrderDetailVO detail(String orderNo);

    /**
     * 照片上传（MinIO order/ 目录）
     *
     * @param file 照片文件
     * @return 照片上传 VO
     */
    OrderUploadVO uploadPhoto(MultipartFile file);

    /**
     * 管理端分页（keyword 匹配订单号/发单人学号）
     *
     * @param adminOrderPageDTO 分页参数
     * @return 管理端分页 VO 分页结果集
     */
    PageResult<AdminOrderVO> adminPage(AdminOrderPageDTO adminOrderPageDTO);

    /**
     * 管理端强制取消（0~4 任意非终态，已支付退款给发单人）
     *
     * @param orderNo 订单号
     * @param orderCancelDTO 订单取消参数
     */
    void adminCancel(String orderNo, OrderCancelDTO orderCancelDTO);

    /**
     * 管理端统计
     *
     * @return 订单统计 VO
     */
    OrderStatsVO stats();

    /**
     * 超时未支付批量取消（定时任务用），返回取消单数
     *
     * @return 取消单数
     */
    int cancelTimeoutUnpaid();

    /**
     * 查询送达超时未确认订单（定时任务用，LIMIT 100）
     *
     * @return 送达超时未确认订单列表
     */
    List<Orders> findTimeoutDelivered();

    /**
     * 完成结算公开入口（定时任务/MQ 消费经 TransactionTemplate 显式包事务调用）
     *
     * @param order 订单实体
     */
    void settleCompletePublic(Orders order);

    /**
     * 按订单号超时未支付取消（MQ 死信消费专用，条件更新天然幂等）
     *
     * @param orderNo 订单号
     * @return true=本次取消成功；false=订单已支付或已取消（幂等跳过）
     */
    boolean cancelExpiredByNo(String orderNo);

    /**
     * 按订单号查询订单实体（MQ 死信消费专用，不存在返回 null 不抛错）
     *
     * @param orderNo 订单号
     * @return 订单实体
     */
    Orders getByOrderNo(String orderNo);

    /**
     * 管理端订单详情（不做身份裁剪，含全部时间线与照片）
     *
     * @param orderNo 订单号
     * @return 订单详情 VO
     */
    OrderDetailVO adminDetail(String orderNo);

    /**
     * 数据看板图表统计（趋势/状态分布/驿站排行/骑手排行）
     *
     * @return 数据看板图表统计 VO
     */
    DashboardStatsVO dashboardStats();
}