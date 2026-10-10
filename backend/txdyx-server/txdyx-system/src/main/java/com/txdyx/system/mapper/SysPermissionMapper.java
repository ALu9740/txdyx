package com.txdyx.system.mapper;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * RBAC 查询 Mapper 接口
 *
 * @author Alu
 * @date 2026-10-10
 */
public interface SysPermissionMapper {

    /**
     * 根据用户ID查询角色ID
     *
     * @param userId 用户ID
     * @return 角色ID
     */
    @Select("SELECT role_id FROM `user` WHERE id = #{userId} AND is_deleted = 0")
    Long selectRoleIdByUserId ( @Param("userId") Long userId) ;

    /**
     * 统计角色下的用户数量
     *
     * @param roleId 角色ID
     * @return 用户数量
     */
    @Select("SELECT COUNT(*) FROM `user` WHERE role_id = #{roleId} AND is_deleted = 0")
    Long countUsersByRoleId ( @Param("roleId") Long roleId) ;
}
