package com.txdyx.wallet.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 提现 DTO（MOCK 渠道）
 *
 * @author Alu
 * @date 2026-10-16
 */
@Data
public class WithdrawDTO {

    @NotNull(message = "提现金额不能为空")
    @DecimalMin(value = "0.01", message = "提现金额至少 0.01 元")
    @DecimalMax(value = "100.00", message = "单笔提现不能超过 100 元")
    @Digits(integer = 8, fraction = 2, message = "金额最多两位小数")
    private BigDecimal amount;
}