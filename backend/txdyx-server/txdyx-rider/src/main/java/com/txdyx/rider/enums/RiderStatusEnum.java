package com.txdyx.rider.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 骑手状态 枚举
 *
 * @author Alu
 * @date 2026-10-16
 */
@Getter
@AllArgsConstructor
public enum RiderStatusEnum {
    /**
     * 0-正常 1-禁用
     */
    NORMAL(0, "正常"),
    DISABLE(1, "禁用");

    private final Integer code;
    private final String name;
}