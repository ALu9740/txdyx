package com.txdyx.user.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 用户性别 枚举
 *
 * @author Alu
 * @date 2026-10-12
 */
@Getter
@AllArgsConstructor
public enum UserGenderEnum {
    /**
     * 性别 0-未知 ，1-男 ，2-女
     */
    UNKNOWN(0, "未知"),
    MALE(1, "男"),
    FEMALE(2, "女");
    private final Integer code;
    private final String name;
}
