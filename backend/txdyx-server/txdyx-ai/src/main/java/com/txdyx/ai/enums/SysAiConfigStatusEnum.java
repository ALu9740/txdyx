package com.txdyx.ai.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 系统 AI 配置状态 枚举
 *
 * @author Alu
 * @date 2026-11-06
 */
@Getter
@AllArgsConstructor
public enum SysAiConfigStatusEnum {
    /**
     * 状态：0启用 1停用
     */
    ENABLE(0, "启用"),
    DISABLE(1, "停用");

    private final Integer code;
    private final String name;
   }
