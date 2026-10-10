package com.txdyx.system.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 系统菜单树 VO
 *
 * @author Alu
 * @date 2026-10-10
 */
@Data
public class SysMenuTreeVO {
    /**
     * 主键ID
     */
    private Long id;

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
     * 类型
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
     * 是否可见
     */
    private Integer visibility;

    /**
     * 状态
     */
    private Integer status;

    /**
     * 子菜单列表
     */
    private List<SysMenuTreeVO> children = new ArrayList<>();
}
