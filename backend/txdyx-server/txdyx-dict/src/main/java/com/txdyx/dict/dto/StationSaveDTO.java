package com.txdyx.dict.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 驿站保存 DTO（新增/编辑共用）
 *
 * @author Alu
 * @date 2026-10-16
 */
@Data
public class StationSaveDTO {

    @NotBlank(message = "驿站名称不能为空")
    @Size(max = 64, message = "驿站名称不能超过 64 字")
    private String name;

    @NotNull(message = "驿站类型不能为空")
    @Min(value = 1, message = "驿站类型：1校内 2校外")
    @Max(value = 2, message = "驿站类型：1校内 2校外")
    private Integer type;

    @Size(max = 256, message = "详细地址不能超过 256 字")
    private String address;

    @NotNull(message = "排序权重不能为空")
    @Min(value = 0, message = "排序权重必须大于等于 0")
    private Integer sortOrder;
}