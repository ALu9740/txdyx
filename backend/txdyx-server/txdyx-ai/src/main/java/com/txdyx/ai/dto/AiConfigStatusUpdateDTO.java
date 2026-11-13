package com.txdyx.ai.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * AI 配置状态更新 DTO
 *
 * @author Alu
 * @date 2026-11-06
 */
@Data
public class AiConfigStatusUpdateDTO {
    @NotNull(message = "状态不能为空")
    @Min(value = 0, message = "状态必须大于等于 0")
    @Max(value = 1, message = "状态必须小于等于 1")
    private Integer status;
}
