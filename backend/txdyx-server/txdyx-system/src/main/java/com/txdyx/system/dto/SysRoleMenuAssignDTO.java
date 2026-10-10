package com.txdyx.system.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 系统角色 菜单分配 DTO
 *
 * @author Alu
 * @date 2026-10-10
 */
@Data
public class SysRoleMenuAssignDTO {
    @NotNull(message = "角色ID不能为空")
    private Long roleId;

    @NotNull(message = "菜单ID列表不能为空")
    private List<Long> menuIds;
}
