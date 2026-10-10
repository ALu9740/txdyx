package com.txdyx.system.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 系统角色 保存 DTO
 *
 * @author Alu
 * @date 2026-10-10
 */
@Data
public class SysRoleSaveDTO {

    private Long id;

    @NotBlank(message = "角色编码不能为空")
    @Size(max = 64, message = "角色编码最多64个字符")
    private String roleCode;

    @NotBlank(message = "角色名称不能为空")
    @Size(max = 64, message = "角色名称最多64个字符")
    private String roleName;

    @Size(max = 255, message = "角色描述最多255个字符")
    private String description;

    private Integer sortOrder = 0;

    @NotNull(message = "状态不能为空")
    @Min(value = 0, message = "状态必须大于等于 0")
    @Max(value = 1, message = "状态必须小于等于 1")
    private Integer status;
}
