package com.txdyx.wallet.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 钱包流水状态 枚举
 *
 * @author Alu
 * @date 2026-10-16
 */
@Getter
@AllArgsConstructor
public enum TransactionStatusEnum {
    /**
     * 状态：SUCCESS-成功/FAIL-失败/PENDING-待处理
     */
    SUCCESS("成功"),
    FAIL("失败"),
    PENDING("待处理");

    private final String name;
}