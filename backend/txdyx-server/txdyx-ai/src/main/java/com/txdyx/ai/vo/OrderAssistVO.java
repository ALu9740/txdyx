package com.txdyx.ai.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 发单助手解析结果 VO
 *
 * @author Alu
 * @date 2026-11-04
 */
@Data
public class OrderAssistVO {
    /**
     * 取件驿站 ID
     */
    private Long stationId;

    /**
     * 驿站名称
     */
    private String stationName;

    /**
     * 取件码
     */
    private String pickupCode;

    /**
     * 快递描述
     */
    private String expressDesc;

    /**
     * 宿舍区 ID
     */
    private Long areaId;

    /**
     * 宿舍区名称
     */
    private String areaName;

    /**
     * 楼栋 ID
     */
    private Long buildingId;

    /**
     * 楼栋名称
     */
    private String buildingName;

    /**
     * 楼层 ID
     */
    private Long floorId;

    /**
     * 楼层号
     */
    private Integer floorNum;

    /**
     * 宿舍 ID
     */
    private Long roomId;

    /**
     * 宿舍号
     */
    private String roomNum;

    /**
     * 金额
     */
    private BigDecimal bounty;

    /**
     * AI 理解的送达时间描述（原文回显，前端提示用户确认）
     */
    private String timeDesc;

    /**
     * 成功回填的字段名列表，如 ["stationName","pickupCode","bounty"]
     */
    private List<String> filled;
}