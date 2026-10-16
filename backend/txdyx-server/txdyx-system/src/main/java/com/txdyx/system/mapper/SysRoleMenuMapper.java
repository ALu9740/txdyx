package com.txdyx.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.txdyx.system.entity.SysRoleMenu;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;

/**
 * 角色-菜单关联 Mapper 接口
 *
 * @author Alu
 * @date 2026-10-10
 */
public interface SysRoleMenuMapper extends BaseMapper<SysRoleMenu> {
    /**
     * 物理删除角色的全部菜单关联
     *
     * @param roleId 角色 ID
     * @return 删除行数
     */
    int physicalDeleteByRoleId(@Param("roleId") Long roleId);
}
