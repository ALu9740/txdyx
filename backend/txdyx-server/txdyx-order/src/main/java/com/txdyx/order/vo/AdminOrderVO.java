package com.txdyx.order.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 管理端订单 VO
 *
 * @author Alu
 * @date 2026-10-17
 */
@Data
public class AdminOrderVO {
    /**
     * 主键ID
     */
    private Long id;

    /**
     * 订单编号
     */
    private String orderNo;

    /**
     * 发单人学号（联表）
     */
    private String userStudentNo;

    /**
     * 发单人昵称（联表）
     */
    private String userNickname;

    /**
     * 骑手昵称（联表，可 null）
     */
    private String riderNickname;

    /**
     * 发单站名称（联表）
     */
    private String stationName;

    /**
     * 快递取件码
     */
    private String pickupCode;

    /**
     * 快递描述（大小/类型/备注）
     */
    private String expressDesc;

    /**
     * 送达地址快照（联表）
     */
    private String deliveryAddress;

    /**
     * 订单金额（联表）
     */
    private BigDecimal bounty;

    /**
     * 订单状态
     */
    private Integer status;

    /**
     * 订单状态名称
     */
    private String statusName;

    /**
     * 订单创建时间
     */
    private LocalDateTime createTime;

    /**
     * 订单支付时间
     */
    private LocalDateTime payTime;

    /**
     * 订单完成时间
     */
    private LocalDateTime completeTime;

    /**
     * 订单取消时间
     */
    private LocalDateTime cancelTime;

    /**
     * 订单取消原因
     */
    private String cancelReason;
}