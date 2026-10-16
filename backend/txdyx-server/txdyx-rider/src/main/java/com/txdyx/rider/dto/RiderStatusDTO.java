package com.txdyx.rider.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 骑手禁用/启用 DTO
 *
 * @author Alu
 * @date 2026-10-16
 */
@Data
public class RiderStatusDTO {

    @NotNull(message = "status 不能为空")
    @Min(value = 0, message = "status 仅支持 0/1")
    @Max(value = 1, message = "status 仅支持 0/1")
    private Integer status;
}