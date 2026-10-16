package com.txdyx.wallet.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 钱包 VO
 *
 * @author Alu
 * @date 2026-10-16
 */
@Data
public class WalletVO {
    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 可用余额
     */
    private BigDecimal balance;
}