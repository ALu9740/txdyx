package com.txdyx.order.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 订单照片类型 枚举
 *
 * @author Alu
 * @date 2026-10-23
 */
@Getter
@AllArgsConstructor
public enum OrderPhotoTypeEnum {
    PICKUP(1, "取件照"),
    DELIVERY(2, "送达照");

    private final Integer type;
    private final String name;
}
