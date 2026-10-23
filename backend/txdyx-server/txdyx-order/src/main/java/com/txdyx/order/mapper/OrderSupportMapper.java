package com.txdyx.order.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.txdyx.dict.vo.DormChainVO;
import com.txdyx.order.vo.*;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

/**
 * 订单支持 Mapper 接口（联表查询）
 *
 * @author Alu
 * @date 2026-10-17
 */
public interface OrderSupportMapper {

    /**
     * 接单大厅：status=1，赏金降序、先发布在前，不含取件码
     *
     * @param page 分页参数
     * @return 接单大厅 VO 分页结果集
     */
    IPage<OrderPoolVO> selectPool(Page<OrderPoolVO> page);

    /**
     * 发单人订单列表
     *
     * @param page 分页参数
     * @param userId 发单人ID
     * @param status 订单状态
     * @return 发单人订单 VO 分页结果集
     */
    IPage<MyOrderVO> selectUserOrders(Page<MyOrderVO> page, @Param("userId") Long userId,
                                     @Param("status") Integer status);

    /**
     * 骑手接单列表
     *
     * @param page 分页参数
     * @param riderUserId 骑手ID
     * @param status 订单状态
     * @return 骑手接单 VO 分页结果集
     */
    IPage<MyOrderVO> selectRiderOrders(Page<MyOrderVO> page, @Param("riderUserId") Long riderUserId,
                                       @Param("status") Integer status);

    /**
     * 管理端分页（keyword 匹配订单号/发单人学号）
     *
     * @param page 分页参数
     * @param keyword 搜索关键词
     * @param status 订单状态
     * @return 管理端分页 VO 分页结果集
     */
    IPage<AdminOrderVO> selectAdminPage(Page<AdminOrderVO> page,
                                        @Param("keyword") String keyword,
                                        @Param("status") Integer status);

    /**
     * 详情（联表一次拿全：发单人/骑手/驿站）
     *
     * @param orderNo 订单编号
     * @return 订单详情 VO
     */
    OrderDetailVO selectDetail(@Param("orderNo") String orderNo);

    /**
     * 今日成交额（今日完成的赏金合计）
     *
     * @return 今日成交额
     */
    BigDecimal selectTodayAmount();

    /**
     * 近 7 日每日新增订单数
     *
     * @return 趋势项列表
     */
    List<DashboardStatsVO.TrendItem> selectTrendCreated();

    /**
     * 近 7 日每日完成订单数与成交额
     *
     * @return 趋势项列表
     */
    List<DashboardStatsVO.TrendItem> selectTrendCompleted();

    /**
     * 各状态订单数量（全量）
     *
     * @return 状态数量列表
     */
    List<DashboardStatsVO.StatusCount> selectStatusCounts();

    /**
     * 驿站单量 TOP5
     *
     * @return 驿站数量列表
     */
    List<DashboardStatsVO.StationCount> selectStationRank();

    /**
     * 骑手完成订单排行 TOP5
     *
     * @return 骑手数量列表
     */
    List<DashboardStatsVO.RiderCount> selectRiderRank();


}