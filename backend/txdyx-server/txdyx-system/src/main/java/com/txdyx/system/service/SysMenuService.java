package com.txdyx.system.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.txdyx.system.dto.SysMenuSaveDTO;
import com.txdyx.system.entity.SysMenu;
import com.txdyx.system.vo.SysMenuTreeVO;

import java.util.List;

/**
 * 系统菜单 服务
 *
 * @author Alu
 * @date 2026-10-10
 */
public interface SysMenuService extends IService<SysMenu> {
    /**
     * 获取菜单树
     *
     * @return 菜单树
     */
    List<SysMenuTreeVO> listMenuTree();

    /**
     * 创建菜单
     *
     * @param sysMenuSaveDTO
     */
    void create(SysMenuSaveDTO sysMenuSaveDTO);

    /**
     * 更新菜单
     *
     * @param sysMenuSaveDTO
     */
    void update(SysMenuSaveDTO sysMenuSaveDTO);

    /**
     * 删除菜单
     *
     * @param id 菜单ID
     */
    void delete(Long id);

    /**
     * 当前登录用户的可见菜单树（仅 menuType=1 且可见且启用的菜单）
     *
     * @return 菜单树
     */
    List<SysMenuTreeVO> myTree();
}
