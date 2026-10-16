package com.txdyx.user.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 用户状态 枚举
 *
 * @author Alu
 * @date 2026-10-11
 */
@Getter
@AllArgsConstructor
public enum UserStatusEnum {
    /**
     * 状态 0-正常 1-禁用
     */
    NORMAL(0, "正常"),
    DISABLE(1, "禁用");
    private final Integer code;
    private final String name;
}
