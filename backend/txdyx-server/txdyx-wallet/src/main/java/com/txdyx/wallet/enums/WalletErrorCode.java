package com.txdyx.wallet.enums;

import com.txdyx.common.core.IErrorCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 钱包模块 状态码
 *
 * @author Alu
 * @date 2026-10-16
 */
@Getter
@AllArgsConstructor
public enum WalletErrorCode implements IErrorCode {

    WALLET_NOT_FOUND(5001, "钱包不存在，请联系管理员"),
    BALANCE_NOT_ENOUGH(5002, "余额不足"),
    AMOUNT_INVALID(5003, "金额必须在 0.01 ~ 100.00 元之间"),
    ;

    private final Integer code;
    private final String message;
}