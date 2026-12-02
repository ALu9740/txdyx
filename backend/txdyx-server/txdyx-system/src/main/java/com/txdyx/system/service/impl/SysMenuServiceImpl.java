package com.txdyx.system.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.txdyx.common.exception.BusinessException;
import com.txdyx.system.convert.SysMenuConvert;
import com.txdyx.system.dto.SysMenuSaveDTO;
import com.txdyx.system.entity.SysMenu;
import com.txdyx.system.entity.SysRoleMenu;
import com.txdyx.system.enums.SystemErrorCode;
import com.txdyx.system.mapper.SysMenuMapper;
import com.txdyx.system.mapper.SysPermissionMapper;
import com.txdyx.system.mapper.SysRoleMenuMapper;
import com.txdyx.system.service.SysMenuService;
import com.txdyx.system.vo.SysMenuTreeVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 系统菜单 服务实现
 *
 * @author Alu
 * @date 2026-10-10
 */
@Service
@RequiredArgsConstructor
public class SysMenuServiceImpl extends ServiceImpl<SysMenuMapper, SysMenu> implements SysMenuService {

    private final SysRoleMenuMapper sysRoleMenuMapper;
    private final SysPermissionMapper sysPermissionMapper;

    @Override
    public List<SysMenuTreeVO> listMenuTree() {
        // 查询所有菜单
        List<SysMenu> sysMenus = lambdaQuery().orderByAsc(SysMenu::getSortOrder).list();
        // 转换为树结构
        List<SysMenuTreeVO> menuTreeVOs = sysMenus.stream()
                .map(SysMenuConvert.INSTANCE::toTreeVO).toList();

        // 构建树结构
        Map<Long, List<SysMenuTreeVO>> menuTreeVOMap = menuTreeVOs.stream()
                .collect(Collectors.groupingBy(SysMenuTreeVO::getParentId));

        // 递归设置子菜单
        menuTreeVOs.forEach(n -> n.setChildren(menuTreeVOMap.getOrDefault(n.getId(), new ArrayList<>())));

        // 过滤出根菜单
        List<SysMenuTreeVO> sysMenuTreeVOS = menuTreeVOMap.getOrDefault(0L, List.of()); // parentId 为 0 的菜单，即根菜单

        return sysMenuTreeVOS;
    }

    @Override
    public void create(SysMenuSaveDTO sysMenuSaveDTO) {
        // 校验父菜单是否存在
        checkParentMenuExist(sysMenuSaveDTO.getParentId());
        // 保存菜单
        save(SysMenuConvert.INSTANCE.toEntity(sysMenuSaveDTO));
    }

    @Override
    public void update(SysMenuSaveDTO sysMenuSaveDTO) {
        // 校验菜单ID是否存在
        if (sysMenuSaveDTO.getId() == null) {
            throw new BusinessException(SystemErrorCode.MENU_ID_REQUIRED);
        }
        // 校验菜单是否存在
        if (getById(sysMenuSaveDTO.getId()) == null) {
            throw new BusinessException(SystemErrorCode.MENU_NOT_FOUND);
        }
        // 校验父菜单是否是自己
        if (sysMenuSaveDTO.getId().equals(sysMenuSaveDTO.getParentId())) {
            throw new BusinessException(SystemErrorCode.MENU_PARENT_SELF);
        }
        // 校验父菜单是否存在
        checkParentMenuExist(sysMenuSaveDTO.getParentId());
        // 校验父菜单是否是自己的子菜单
        checkNotDescendant(sysMenuSaveDTO.getId(), sysMenuSaveDTO.getParentId());
        // 更新菜单
        updateById(SysMenuConvert.INSTANCE.toEntity(sysMenuSaveDTO));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        // 校验菜单是否存在
        if (getById(id) == null) {
            throw new BusinessException(SystemErrorCode.MENU_NOT_FOUND);
        }
        // 校验菜单是否有子菜单
        Long childCount = lambdaQuery().eq(SysMenu::getParentId, id).count();
        if (childCount > 0) {
            throw new BusinessException(SystemErrorCode.MENU_HAS_CHILDREN);
        }
        // 删除菜单
        removeById(id);
        // 删除角色菜单关联
        sysRoleMenuMapper.delete(new LambdaQueryWrapper<SysRoleMenu>().eq(SysRoleMenu::getMenuId, id));
    }

    @Override
    public List<SysMenuTreeVO> myTree() {
        // 获取当前用户ID
        Long userId = StpUtil.getLoginIdAsLong();
        // 查用户角色（无角色返回空树）
        Long roleId = sysPermissionMapper.selectRoleIdByUserId(userId);
        if (roleId == null) {
            return List.of();
        }
        // 查角色已分配的菜单ID
        List<SysRoleMenu> roleMenus = sysRoleMenuMapper.selectList(
                new LambdaQueryWrapper<SysRoleMenu>().eq(SysRoleMenu::getRoleId, roleId));
        if (roleMenus.isEmpty()) {
            return List.of();
        }
        List<Long> menuIds = roleMenus.stream().map(SysRoleMenu::getMenuId).distinct().toList();
        // 只取可见、启用、类型为菜单（menuType=1）的节点，按钮权限不进侧边栏
        List<SysMenu> menus = lambdaQuery()
                .in(SysMenu::getId, menuIds)
                .eq(SysMenu::getMenuType, 1)
                .eq(SysMenu::getVisibility, 1)
                .eq(SysMenu::getStatus, 0)
                .orderByAsc(SysMenu::getSortOrder)
                .list();
        if (menus.isEmpty()) {
            return List.of();
        }
        // 组树：与 listMenuTree 相同算法，但只在可见节点集合内挂父子关系
        List<SysMenuTreeVO> voList = menus.stream().map(SysMenuConvert.INSTANCE::toTreeVO).toList();
        Map<Long, List<SysMenuTreeVO>> grouped = voList.stream()
                .collect(Collectors.groupingBy(SysMenuTreeVO::getParentId));
        voList.forEach(n -> n.setChildren(grouped.getOrDefault(n.getId(), new ArrayList<>())));
        // 只返回可见集合内的根节点，避免被逻辑删除父节点带出孤儿
        Set<Long> visibleIds = voList.stream().map(SysMenuTreeVO::getId).collect(Collectors.toSet());
        return voList.stream()
                .filter(n -> n.getParentId() == null || n.getParentId() == 0 || !visibleIds.contains(n.getParentId()))
                .map(n -> {
                    if (n.getParentId() != null && n.getParentId() != 0 && !visibleIds.contains(n.getParentId())) {
                        n.setParentId(0L);
                    }
                    return n;
                })
                .toList();
    }

    //检查父菜单是否存在
    private void checkParentMenuExist(Long parentId) {
        if (parentId != 0 && getById(parentId) == null) {
            throw new BusinessException(SystemErrorCode.MENU_PARENT_NOT_FOUND);
        }
    }

    // 校验父菜单是否是自己的子菜单
    private void checkNotDescendant(Long menuId, Long newParentId) {
        Long cursor = newParentId;
        int maxDepth = 20; // 防御上限
        while (cursor != null && cursor != 0 && maxDepth-- > 0) {
            if (cursor.equals(menuId)) {
                throw new BusinessException(SystemErrorCode.MENU_PARENT_DESCENDANT);
            }
            SysMenu parent = getById(cursor);
            cursor = parent == null ? null : parent.getParentId();
        }
    }
}