package com.txdyx.order.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 接单大厅 VO（骑手可见，不含取件码）
 *
 * @author Alu
 * @date 2026-10-17
 */
@Data
public class OrderPoolVO {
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
     * 送达地址快照
     */
    private String deliveryAddress;

    /**
     * 快递描述（大小/类型/备注）
     */
    private String expressDesc;

    /**
     * 赏金金额
     */
    private BigDecimal bounty;

    /**
     * 期望送达时间
     */
    private LocalDateTime expectTime;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}