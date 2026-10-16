package com.txdyx.dict.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 楼层保存 DTO
 *
 * @author Alu
 * @date 2026-10-16
 */
@Data
public class DormFloorDTO {

    @NotNull(message = "所属楼栋不能为空")
    private Long buildingId;

    @NotNull(message = "楼层号不能为空")
    @Min(value = -3, message = "楼层号范围 -3 ~ 30")
    @Max(value = 30, message = "楼层号范围 -3 ~ 30")
    private Integer floorNum;
}