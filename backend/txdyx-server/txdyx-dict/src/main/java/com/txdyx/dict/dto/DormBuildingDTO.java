package com.txdyx.dict.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 楼栋保存 DTO
 *
 * @author Alu
 * @date 2026-10-16
 */
@Data
public class DormBuildingDTO {

    @NotNull(message = "所属宿舍区不能为空")
    private Long areaId;

    @NotBlank(message = "楼栋号不能为空")
    @Size(max = 64, message = "楼栋号不能超过 64 字")
    private String name;
}