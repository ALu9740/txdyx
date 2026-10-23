package com.txdyx.order.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 我的订单 VO（发单人/骑手列表共用）
 *
 * @author Alu
 * @date 2026-10-17
 */
@Data
public class MyOrderVO {
    /**
     * 主键ID
     */
    private Long id;

    /**
     * 订单编号
     */
    private String orderNo;

    /**
     * 驿站名（联表）
     */
    private String stationName;

    /**
     * 送达地址快照（联表）
     */
    private String deliveryAddress;

    /**
     * 快递描述（大小/类型/备注）
     */
    private String expressDesc;

    /**
     * 订单金额（联表）
     */
    private BigDecimal bounty;

    /**
     * 订单状态
     */
    private Integer status;

    /**
     * 状态名（后端转好，前端免映射）
     */
    private String statusName;

    /**
     * 预计送达时间
     */
    private LocalDateTime expectTime;

    /**
     * 订单创建时间
     */
    private LocalDateTime createTime;

    /**
     * 对方昵称：发单人视角=骑手昵称，骑手视角=发单人昵称（联表，可为 null）
     */
    private String peerNickname;
}