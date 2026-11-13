package com.txdyx.ai.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 风控告警处理 DTO
 *
 * @author Alu
 * @date 2026-11-04
 */
@Data
public class RiskHandleDTO {

    /**
     * 处理动作：1忽略 2处置
     */
    @NotNull(message = "处理动作不能为空")
    @Min(value = 1, message = "处理动作不合法")
    @Max(value = 2, message = "处理动作不合法")
    private Integer status;

    @Size(max = 256, message = "处理备注不能超过 256 字")
    private String handleRemark;
}