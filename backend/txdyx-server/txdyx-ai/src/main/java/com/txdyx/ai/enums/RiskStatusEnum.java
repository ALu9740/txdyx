package com.txdyx.ai.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 风控告警状态 枚举
 *
 * @author Alu
 * @date 2026-11-04
 */
@Getter
@AllArgsConstructor
public enum RiskStatusEnum {

    PENDING(0, "待处理"),
    IGNORED(1, "已忽略"),
    HANDLED(2, "已处置"),
    ;

    private final Integer code;
    private final String text;
}