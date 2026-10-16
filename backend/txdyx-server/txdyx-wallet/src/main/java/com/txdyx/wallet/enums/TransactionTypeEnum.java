package com.txdyx.wallet.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 钱包流水类型 枚举
 *
 * @author Alu
 * @date 2026-10-16
 */
@Getter
@AllArgsConstructor
public enum TransactionTypeEnum {
    /**
     * 类型：RECHARGE-充值/PAY-支付赏金/REFUND-退款/RELEASE-释放赏金/WITHDRAW-提现
     */
    RECHARGE("充值"),
    PAY("支付赏金"),
    REFUND("退款"),
    RELEASE("释放赏金"),
    WITHDRAW("提现");

    private final String name;
}