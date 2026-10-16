package com.txdyx.user.dto;

import lombok.Data;

/**
 * 用户角色分配 DTO
 *
 * @author Alu
 * @date 2026-10-11
 */
@Data
public class UserRoleAssignDTO {
    /** 角色ID，null 表示清除角色 */
    private Long roleId;
}
