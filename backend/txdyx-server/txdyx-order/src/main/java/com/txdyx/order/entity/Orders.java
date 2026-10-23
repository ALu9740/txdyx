package com.txdyx.order.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.txdyx.common.core.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单 实体
 *
 * @author Alu
 * @date 2026-10-17
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("orders")
public class Orders extends BaseEntity {

    /**
     * 订单编号
     */
    private String orderNo;

    /**
     * 发单人ID，关联user.id
     */
    private Long userId;

    /**
     * 代取人ID，关联user.id（接单前为NULL）
     */
    private Long riderId;

    /**
     * 取件驿站ID
     */
    private Long stationId;

    /**
     * 快递取件码
     */
    private String pickupCode;

    /**
     * 快递描述（大小/类型/备注）
     */
    private String expressDesc;

    /**
     * 送达宿舍ID
     */
    private Long dormRoomId;

    /**
     * 送达地址快照
     */
    private String deliveryAddress;

    /**
     * 赏金金额
     */
    private BigDecimal bounty;

    /**
     * 期望送达时间
     */
    private LocalDateTime expectTime;

    /**
     * 订单状态：0待支付 1待接单 2已接单 3配送中 4已送达 5已完成 6已取消
     */
    private Integer status;

    /**
     * 支付时间
     */
    private LocalDateTime payTime;

    /**
     * 接单时间
     */
    private LocalDateTime acceptTime;

    /**
     * 取件时间
     */
    private LocalDateTime pickupTime;

    /**
     * 送达时间
     */
    private LocalDateTime deliverTime;

    /**
     * 完成时间
     */
    private LocalDateTime completeTime;

    /**
     * 取消时间
     */
    private LocalDateTime cancelTime;

    /**
     * 取消原因
     */
    private String cancelReason;

    /**
     * 是否系统自动派单：0否 1是
     */
    private Integer isAutoDispatch;
}