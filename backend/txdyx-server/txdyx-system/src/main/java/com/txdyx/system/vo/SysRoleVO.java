package com.txdyx.system.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 系统角色 VO
 *
 * @author Alu
 * @date 2026-10-10
 */
@Data
public class SysRoleVO {
    /**
     * 主键ID
     */
    private Long id;
    /**
     * 角色编码
     */
    private String roleCode;
    /**
     * 角色名称
     */
    private String roleName;
    /**
     * 角色描述
     */
    private String description;
    /**
     * 排序
     */
    private Integer sortOrder;
    /**
     * 状态
     */
    private Integer status;
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}
