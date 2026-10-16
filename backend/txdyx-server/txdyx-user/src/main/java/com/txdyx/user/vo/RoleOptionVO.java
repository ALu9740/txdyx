package com.txdyx.user.vo;

import lombok.Data;

/**
 * 角色选项 VO
 *
 * @author Alu
 * @date 2026-10-11
 */
@Data
public class RoleOptionVO {
    /**
     * 主键ID
     */
    private Long id;

    /**
     * 角色名称
     */
    private String roleName;

    /**
     * 角色编码
     */
    private String roleCode;
}
