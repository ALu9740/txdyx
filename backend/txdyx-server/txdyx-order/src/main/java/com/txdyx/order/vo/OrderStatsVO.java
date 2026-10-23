package com.txdyx.order.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 订单统计 VO（管理端数据看板）
 *
 * @author Alu
 * @date 2026-10-17
 */
@Data
public class OrderStatsVO {

    /**
     * 今日新增订单数
     */
    private Long todayOrders;

    /**
     * 当前待支付
     */
    private Long pendingPay;

    /**
     * 当前待接单
     */
    private Long pendingAccept;

    /**
     * 进行中（已接单+配送中+已送达）
     */
    private Long processing;

    /**
     * 今日完成订单数
     */
    private Long todayCompleted;

    /**
     * 今日成交额（今日完成订单赏金合计）
     */
    private BigDecimal todayAmount;
}