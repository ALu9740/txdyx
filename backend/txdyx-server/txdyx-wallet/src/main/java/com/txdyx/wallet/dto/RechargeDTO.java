package com.txdyx.wallet.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 充值 DTO（MOCK 渠道，接真实支付时再补渠道字段）
 *
 * @author Alu
 * @date 2026-10-16
 */
@Data
public class RechargeDTO {

    @NotNull(message = "充值金额不能为空")
    @DecimalMin(value = "0.01", message = "充值金额至少 0.01 元")
    @DecimalMax(value = "100.00", message = "单笔充值不能超过 100 元")
    @Digits(integer = 8, fraction = 2, message = "金额最多两位小数")
    private BigDecimal amount;
}