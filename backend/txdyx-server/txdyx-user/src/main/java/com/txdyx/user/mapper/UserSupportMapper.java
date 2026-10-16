package com.txdyx.user.mapper;

import com.txdyx.user.vo.RoleOptionVO;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 用户支持 Mapper 接口
 *
 * @author Alu
 * @date 2026-10-11
 */
public interface UserSupportMapper {

    /**
     * 初始化钱包
     *
     * @param userId
     */
    void insertWallet ( @Param("userId") Long userId) ;

    /**
     * 校验宿舍房间是否存在
     *
     * @param roomId 宿舍房间 ID
     * @return 是否存在
     */
    long countDormRoom ( @Param("roomId") Long roomId) ;

    /**
     * 校验角色是否存在
     *
     * @param roleId 角色 ID
     * @return 是否存在
     */
    long countEnabledRole ( @Param("roleId") Long roleId) ;

    /**
     * 查询角色名称
     *
     * @param roleId 角色 ID
     * @return 角色名称
     */
    String selectRoleName ( @Param("roleId") Long roleId) ;

    /**
     * 查询启用角色选项（排除超级管理员角色）
     *
     * @return 角色选项列表
     */
    List<RoleOptionVO> selectEnabledRoles();

    /**
     * 查询角色编码
     *
     * @param roleId 角色 ID
     * @return 角色编码
     */
    String selectRoleCodeByRoleId (@Param("roleId") Long roleId);

}
