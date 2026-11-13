package com.txdyx.ai.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 系统 AI 配置是否默认 枚举
 *
 * @author Alu
 * @date 2026-11-06
 */
@Getter
@AllArgsConstructor
public enum SysAiConfigIsDefaultEnum {
    /**
     * 是否默认模型：0否 1是
     */
    NO(0, "否"),
    YES(1, "是");

    private final Integer code;
    private final String name;
}
