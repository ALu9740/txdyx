package com.txdyx.rider.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 骑手审核驳回 DTO
 *
 * @author Alu
 * @date 2026-10-16
 */
@Data
public class RiderRejectDTO {

    @NotBlank(message = "驳回原因不能为空")
    @Size(max = 256, message = "驳回原因长度不能超过256")
    private String remark;
}