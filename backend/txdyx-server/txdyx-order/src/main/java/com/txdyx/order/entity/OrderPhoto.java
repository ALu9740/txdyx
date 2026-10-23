package com.txdyx.order.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.txdyx.common.core.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 订单照片 实体
 *
 * @author Alu
 * @date 2026-10-17
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("order_photo")
public class OrderPhoto extends BaseEntity {

    /**
     * 订单ID
     */
    private Long orderId;

    /**
     * 照片 objectName（MinIO 路径）
     */
    private String url;

    /**
     * 照片类型：1取件照片 2送达照片
     */
    private Integer type;
}