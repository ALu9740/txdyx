package com.txdyx.rider.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 骑手审核状态 枚举
 *
 * @author Alu
 * @date 2026-10-16
 */
@Getter
@AllArgsConstructor
public enum RiderAuditStatusEnum {
    /**
     * 0-待审核 1-通过 2-驳回
     */
    PENDING(0, "待审核"),
    APPROVED(1, "已通过"),
    REJECTED(2, "已驳回");

    private final Integer code;
    private final String name;
}