package com.txdyx.dict.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 驿站分页 DTO（管理端）
 *
 * @author Alu
 * @date 2026-10-16
 */
@Data
public class StationPageDTO {
    @NotNull(message = "pageNum 不能为空")
    @Min(value = 1, message = "pageNum 必须大于等于 1")
    private Long pageNum;

    @NotNull(message = "pageSize 不能为空")
    @Min(value = 1, message = "pageSize 必须大于等于 1")
    @Max(value = 100, message = "pageSize 必须小于等于 100")
    private Long pageSize;

    /**
     * 名称/地址 模糊查询（可选）
     */
    private String keyword;

    /**
     * 状态筛选 0正常 1停用（可选）
     */
    private Integer status;
}