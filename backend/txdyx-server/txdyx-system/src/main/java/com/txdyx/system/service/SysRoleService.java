package com.txdyx.system.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.txdyx.common.core.PageResult;
import com.txdyx.system.dto.SysRoleMenuAssignDTO;
import com.txdyx.system.dto.SysRolePageDTO;
import com.txdyx.system.dto.SysRoleSaveDTO;
import com.txdyx.system.entity.SysRole;
import com.txdyx.system.vo.SysRoleVO;

import java.util.List;

/**
 * 系统角色 服务接口
 *
 * @author Alu
 * @date 2026-10-10
 */
public interface SysRoleService extends IService<SysRole> {
    /**
     * 分页查询系统角色
     *
     * @param sysRolePageDTO 分页查询参数
     * @return 分页查询结果集
     */
    PageResult<SysRoleVO> page(SysRolePageDTO sysRolePageDTO);

    /**
     * 创建系统角色
     *
     * @param sysRoleSaveDTO 系统角色创建参数
     */
    void create(SysRoleSaveDTO sysRoleSaveDTO);

    /**
     * 更新系统角色
     *
     * @param sysRoleSaveDTO 系统角色更新参数
     */
    void update(SysRoleSaveDTO sysRoleSaveDTO);

     /**
     * 删除系统角色
     *
     * @param id 角色ID
     */
    void delete(Long id);

    /**
     * 给系统角色分配菜单
     *
     * @param sysRoleMenuAssignDTO 分配菜单参数
     */
    void assignMenu(SysRoleMenuAssignDTO sysRoleMenuAssignDTO);

    /**
     * 获取系统角色已分配的菜单ID列表
     *
     * @param roleId 角色ID
     * @return 角色已分配的菜单ID列表
     */
    List<Long> getMenuIds(Long roleId);
}
