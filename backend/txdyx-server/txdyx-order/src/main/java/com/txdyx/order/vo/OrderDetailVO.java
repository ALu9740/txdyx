package com.txdyx.order.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 订单详情 VO（按身份裁剪取件码/照片可见性）
 *
 * @author Alu
 * @date 2026-10-17
 */
@Data
public class OrderDetailVO {
    /**
     * 主键ID
     */
    private Long id;
    /**
     * 订单编号
     */
    private String orderNo;

    /**
     * 发单人昵称（联表）
     */
    private String userNickname;
    /**
     * 发单人学号（联表）
     */
    private String userStudentNo;
    /**
     * 接单骑手昵称（联表，可 null）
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
     * 订单预计送达时间
     */
    private LocalDateTime expectTime;
    /**
     * 订单创建时间
     */
    private LocalDateTime createTime;
    /**
     * 订单支付时间
     */
    private LocalDateTime payTime;
    /**
     * 订单接单时间
     */
    private LocalDateTime acceptTime;
    /**
     * 订单取件时间
     */
    private LocalDateTime pickupTime;
    /**
     * 订单送达时间
     */
    private LocalDateTime deliverTime;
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

    /**
     * 发单人ID（身份裁剪用）
     */
    private Long ownerUserId;

    /**
     * 接单骑手ID（身份裁剪用）
     */
    private Long orderRiderId;

    /**
     * 照片（预览 URL 已转换）
     */
    private List<PhotoItem> photos = new ArrayList<>();

    @Data
    public static class PhotoItem {
        private String url;
        private Integer type;
    }
}