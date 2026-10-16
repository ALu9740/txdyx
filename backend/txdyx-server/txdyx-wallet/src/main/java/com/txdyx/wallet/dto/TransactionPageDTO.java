package com.txdyx.wallet.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 钱包流水分页 DTO（C端）
 *
 * @author Alu
 * @date 2026-10-16
 */
@Data
public class TransactionPageDTO {
    @NotNull(message = "pageNum 不能为空")
    @Min(value = 1, message = "pageNum 必须大于等于 1")
    private Long pageNum;

    @NotNull(message = "pageSize 不能为空")
    @Min(value = 1, message = "pageSize 必须大于等于 1")
    @Max(value = 100, message = "pageSize 必须小于等于 100")
    private Long pageSize;

    /**
     * 类型筛选：RECHARGE/PAY/REFUND/RELEASE/WITHDRAW （可选）
     */
    private String type;
}