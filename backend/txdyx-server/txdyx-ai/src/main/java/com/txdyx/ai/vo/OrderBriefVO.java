package com.txdyx.ai.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单简要 VO
 *
 * @author Alu
 * @date 2026-11-04
 */
@Data
public class OrderBriefVO {

    /**
     * 订单编号
     */
    private String orderNo;

    /**
     * 驿站名称
     */
    private String stationName;

    /**
     * 订单状态
     */
    private Integer status;

    /**
     * 订单金额
     */
    private BigDecimal bounty;

    /**
     * 预计时间
     */
    private LocalDateTime expectTime;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}