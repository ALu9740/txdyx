package com.txdyx.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.txdyx.common.core.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 系统菜单/权限 实体
 *
 * @author Alu
 * @date 2026-10-10
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_menu")
public class SysMenu extends BaseEntity {

    /**
     * 父菜单ID
     */
    private Long parentId;

    /**
     * 菜单名称
     */
    private String menuName;

    /**
     * 前端路由路径
     */
    private String menuPath;

    /**
     * 权限标识
     */
    private String permsCode;

    /**
     * 类型 1-菜单 2-按钮
     */
    private Integer menuType;

    /**
     * 菜单图标
     */
    private String icon;

    /**
     * 排序
     */
    private Integer sortOrder;

    /**
     * 是否可见 0-隐藏 1-显示
     */
    private Integer visibility;

    /**
     * 状态 0-正常 1-禁用
     */
    private Integer status;
}
