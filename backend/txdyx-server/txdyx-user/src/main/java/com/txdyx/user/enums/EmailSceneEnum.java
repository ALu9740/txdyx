package com.txdyx.user.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 邮箱场景 枚举
 *
 * @author Alu
 * @date 2026-10-12
 */
@Getter
@AllArgsConstructor
public enum EmailSceneEnum {
    /**
     * 场景: register-注册 / reset-重置密码
     * */
    REGISTER("register", "注册"),
    RESET("reset", "重置密码");
    private final String scene;
    private final String desc;
}
