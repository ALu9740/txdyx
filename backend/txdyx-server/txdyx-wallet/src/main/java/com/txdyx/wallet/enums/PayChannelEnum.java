package com.txdyx.wallet.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 支付渠道 枚举
 *
 * @author Alu
 * @date 2026-10-16
 */
@Getter
@AllArgsConstructor
public enum PayChannelEnum {
    /**
     * 支付渠道：MOCK-模拟支付/WECHAT-微信支付/ALIPAY-支付宝支付
     */
    MOCK("模拟"),
    WECHAT("微信"),
    ALIPAY("支付宝");

    private final String name;
}