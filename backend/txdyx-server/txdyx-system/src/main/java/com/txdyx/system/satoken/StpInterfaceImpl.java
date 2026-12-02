package com.txdyx.system.satoken;

import cn.dev33.satoken.stp.StpInterface;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.txdyx.common.constant.CacheConstants;
import com.txdyx.common.util.CacheService;
import com.txdyx.system.entity.SysMenu;
import com.txdyx.system.entity.SysRole;
import com.txdyx.system.entity.SysRoleMenu;
import com.txdyx.system.enums.SysRoleStatusEnum;
import com.txdyx.system.mapper.SysMenuMapper;
import com.txdyx.system.mapper.SysPermissionMapper;
import com.txdyx.system.mapper.SysRoleMapper;
import com.txdyx.system.mapper.SysRoleMenuMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Sa-Token 权限数据源
 * 角色: user.role_id -> sys_role.role_code
 * 权限: user.role_id -> sys_role_menu -> sys_menu.perms_code
 *
 * @author Alu
 * @date 2026-10-10
 */
@Component
@RequiredArgsConstructor
public class StpInterfaceImpl implements StpInterface {

    private final SysRoleMapper sysRoleMapper;
    private final SysMenuMapper sysMenuMapper;
    private final SysRoleMenuMapper sysRoleMenuMapper;
    private final SysPermissionMapper sysPermissionMapper;
    private final CacheService cacheService;

    /**
     * 获取用户权限列表（权限校验时触发，走缓存）
     * @param o 用户对象
     * @param s 用户ID
     * @return 用户权限列表
     */
    @Override
    public List<String> getPermissionList(Object o, String s) {
        Long userId = Long.parseLong(o.toString());
        String key = cacheService.versionedKey(CacheConstants.AUTH_VER,
                CacheConstants.PREFIX + "auth:perm:" + userId);
        return cacheService.getOrLoad(key, CacheConstants.AUTH_TTL, () -> {
            // 查询用户角色
            SysRole role = getEnabledRole(userId);
            if (role == null) {
                return new ArrayList<String>();
            }
            // 查询角色下的菜单关联
            List<SysRoleMenu> roleMenus = sysRoleMenuMapper.selectList(
                    new LambdaQueryWrapper<SysRoleMenu>().eq(SysRoleMenu::getRoleId, role.getId()));
            if (roleMenus.isEmpty()) {
                return new ArrayList<String>();
            }
            // 查询菜单详情
            List<Long> menuIds = roleMenus.stream().map(SysRoleMenu::getMenuId).toList();
            return new ArrayList<>(sysMenuMapper.selectBatchIds(menuIds).stream()
                    .filter(m -> m.getStatus() == 0)
                    .map(SysMenu::getPermsCode)
                    .filter(Objects::nonNull)
                    .filter(StringUtils::hasText)
                    .toList());
        });
    }

    /**
     * 获取用户角色列表（每个 B 端请求都会触发，走缓存）
     * @param o 用户对象
     * @param s 用户ID
     * @return 用户角色列表
     */
    @Override
    public List<String> getRoleList(Object o, String s) {
        Long userId = Long.parseLong(o.toString());
        String key = cacheService.versionedKey(CacheConstants.AUTH_VER,
                CacheConstants.PREFIX + "auth:role:" + userId);
        return cacheService.getOrLoad(key, CacheConstants.AUTH_TTL, () -> {
            // 查询用户角色
            SysRole role = getEnabledRole(userId);
            if (role == null) {
                return new ArrayList<String>();
            }
            return new ArrayList<>(List.of(role.getRoleCode()));
        });
    }

    /**
     * 取用户的有效角色：无角色 / 角色被禁用 / 角色不存在均返回 null
     */
    private SysRole getEnabledRole(Long userId) {
        //查询用户角色ID
        Long roleId = sysPermissionMapper.selectRoleIdByUserId(userId);
        if (roleId == null) {
            return null;
        }
        //查询角色详情
        SysRole role = sysRoleMapper.selectById(roleId);
        if (role == null || role.getStatus() != SysRoleStatusEnum.NORMAL.getCode()) {
            return null;
        }
        return role;
    }
}
