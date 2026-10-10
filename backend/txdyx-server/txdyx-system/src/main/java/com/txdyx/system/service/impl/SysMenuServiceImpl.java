package com.txdyx.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.txdyx.common.exception.BusinessException;
import com.txdyx.system.convert.SysMenuConvert;
import com.txdyx.system.dto.SysMenuSaveDTO;
import com.txdyx.system.entity.SysMenu;
import com.txdyx.system.entity.SysRoleMenu;
import com.txdyx.system.mapper.SysMenuMapper;
import com.txdyx.system.mapper.SysRoleMenuMapper;
import com.txdyx.system.service.SysMenuService;
import com.txdyx.system.vo.SysMenuTreeVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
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
            throw new BusinessException("菜单ID不能为空");
        }
        // 校验菜单是否存在
        if (getById(sysMenuSaveDTO.getId()) == null) {
            throw new BusinessException("菜单不存在");
        }
        // 校验父菜单是否是自己
        if (sysMenuSaveDTO.getId().equals(sysMenuSaveDTO.getParentId())) {
            throw new BusinessException("父级菜单不能是自己");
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
            throw new BusinessException("菜单不存在");
        }
        // 校验菜单是否有子菜单
        Long childCount = lambdaQuery().eq(SysMenu::getParentId, id).count();
        if (childCount > 0) {
            throw new BusinessException("存在子菜单，请先删除子菜单");
        }
        // 删除菜单
        removeById(id);
        // 删除角色菜单关联
        sysRoleMenuMapper.delete(new LambdaQueryWrapper<SysRoleMenu>().eq(SysRoleMenu::getMenuId, id));
    }

    //检查父菜单是否存在
    private void checkParentMenuExist(Long parentId) {
        if (parentId != 0 && getById(parentId) == null) {
            throw new BusinessException("父菜单不存在");
        }
    }

    // 校验父菜单是否是自己的子菜单
    private void checkNotDescendant(Long menuId, Long newParentId) {
        Long cursor = newParentId;
        int maxDepth = 20; // 防御上限
        while (cursor != null && cursor != 0 && maxDepth-- > 0) {
            if (cursor.equals(menuId)) {
                throw new BusinessException("父级菜单不能是自己的子菜单");
            }
            SysMenu parent = getById(cursor);
            cursor = parent == null ? null : parent.getParentId();
        }
    }
}