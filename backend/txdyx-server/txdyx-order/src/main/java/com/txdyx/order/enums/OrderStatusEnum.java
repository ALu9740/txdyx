package com.txdyx.order.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 订单状态 枚举
 *
 * @author Alu
 * @date 2026-10-17
 */
@Getter
@AllArgsConstructor
public enum OrderStatusEnum {

    PENDING_PAY(0, "待支付"),
    PENDING_ACCEPT(1, "待接单"),
    ACCEPTED(2, "已接单"),
    DELIVERING(3, "配送中"),
    DELIVERED(4, "已送达"),
    COMPLETED(5, "已完成"),
    CANCELLED(6, "已取消");

    private final Integer code;
    private final String name;

    /**
     * 根据状态码获取状态名称
     * @param code 状态码
     * @return 状态名称
     */
    public static String nameOf(Integer code) {
        return Arrays.stream(values())
                .filter(s -> s.code.equals(code))
                .map(OrderStatusEnum::getName)
                .findFirst()
                .orElse("未知");
    }
}