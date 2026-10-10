package com.txdyx.system.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 系统角色状态 枚举
 *
 * @author Alu
 * @date 2026-10-10
 */
@Getter
@AllArgsConstructor
public enum SysRoleStatusEnum {
    /**
     * 状态 0-正常 1-禁用
     */
    NORMAL(0, "正常"),
    DISABLED(1, "禁用");
    private final Integer code;
    private final String name;
}
