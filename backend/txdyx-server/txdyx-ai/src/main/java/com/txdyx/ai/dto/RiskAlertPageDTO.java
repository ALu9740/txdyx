package com.txdyx.ai.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 风险告警分页查询参数
 *
 * @author Alu
 * @date 2026-11-06
 */
@Data
public class RiskAlertPageDTO {
    @NotNull(message = "pageNum 不能为空")
    @Min(value = 1, message = "pageNum 必须大于等于 1")
    private Long pageNum;

    @NotNull(message = "pageSize 不能为空")
    @Min(value = 1, message = "pageSize 必须大于等于 1")
    @Max(value = 100, message = "pageSize 必须小于等于 100")
    private Long pageSize;

    // 风险类型
    private String riskType;

    // 状态
    private Integer status;
}
