package com.txdyx.dict.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 宿舍区保存 DTO
 *
 * @author Alu
 * @date 2026-10-16
 */
@Data
public class DormAreaDTO {

    @NotBlank(message = "宿舍区名称不能为空")
    @Size(max = 64, message = "宿舍区名称不能超过 64 字")
    private String name;
}