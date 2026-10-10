package com.txdyx.system.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.toolkit.Db;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.txdyx.common.core.PageResult;
import com.txdyx.common.exception.BusinessException;
import com.txdyx.system.convert.SysRoleConvert;
import com.txdyx.system.dto.SysRoleMenuAssignDTO;
import com.txdyx.system.dto.SysRolePageDTO;
import com.txdyx.system.dto.SysRoleSaveDTO;
import com.txdyx.system.entity.SysRole;
import com.txdyx.system.entity.SysRoleMenu;
import com.txdyx.system.mapper.SysMenuMapper;
import com.txdyx.system.mapper.SysPermissionMapper;
import com.txdyx.system.mapper.SysRoleMapper;
import com.txdyx.system.mapper.SysRoleMenuMapper;
import com.txdyx.system.service.SysRoleService;
import com.txdyx.system.vo.SysRoleVO;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 系统角色 服务实现
 *
 * @author Alu
 * @date 2026-10-10
 */
@Service
@RequiredArgsConstructor
public class SysRoleServiceImpl extends ServiceImpl<SysRoleMapper, SysRole> implements SysRoleService {

    private final SysRoleMenuMapper sysRoleMenuMapper;
    private final SysMenuMapper sysMenuMapper;
    private final SysPermissionMapper sysPermissionMapper;


    @Override
    public PageResult<SysRoleVO> page(SysRolePageDTO sysRolePageDTO) {
        // 分页查询
        Page<SysRole> sysRolePage = new Page<>(sysRolePageDTO.getPageNum(), sysRolePageDTO.getPageSize());
        // 构建查询条件
        LambdaQueryWrapper<SysRole> sysRoleLambdaQueryWrapper = new LambdaQueryWrapper<SysRole>()
                .eq(sysRolePageDTO.getStatus() != null, SysRole::getStatus, sysRolePageDTO.getStatus())
                .and(StrUtil.isNotBlank(sysRolePageDTO.getKeyword()),w -> w
                        .like(SysRole::getRoleName, sysRolePageDTO.getKeyword())
                        .or()
                        .like(SysRole::getRoleCode, sysRolePageDTO.getKeyword()))
                        .orderByAsc(SysRole::getSortOrder);
        this.page(sysRolePage, sysRoleLambdaQueryWrapper);
        return PageResult.of(sysRolePage.getTotal(), sysRolePage.getCurrent(), sysRolePage.getSize(), SysRoleConvert.INSTANCE.toVOList(sysRolePage.getRecords()));
    }

    @Override
    public void create(SysRoleSaveDTO sysRoleSaveDTO) {
        // 校验角色编码是否存在
        Long count = lambdaQuery().eq(SysRole::getRoleCode,sysRoleSaveDTO.getRoleCode()).count();
        if(count > 0){
            throw new BusinessException("角色编码已存在");
        }
        try {
            // 创建角色
            save(SysRoleConvert.INSTANCE.toEntity(sysRoleSaveDTO));
        } catch (DuplicateKeyException e) {
            throw new BusinessException("角色编码已存在");
        }
    }

    @Override
    public void update(SysRoleSaveDTO sysRoleSaveDTO) {
        // 校验角色ID是否存在
        if(sysRoleSaveDTO.getId() == null){
            throw new BusinessException("角色ID不能为空");
        }
        // 校验角色编码是否存在
        SysRole exitRole = getById(sysRoleSaveDTO.getId());
        if(exitRole == null){
            throw new BusinessException("角色不存在");
        }
        // 校验角色编码是否可修改
        if (!exitRole.getRoleCode().equals(sysRoleSaveDTO.getRoleCode())){
            if ("super_admin".equals(exitRole.getRoleCode())){
                throw new BusinessException("超级管理员角色编码不能修改");
            }
            Long count = lambdaQuery().eq(SysRole::getRoleCode,sysRoleSaveDTO.getRoleCode()).count();
            if(count > 0){
                throw new BusinessException("角色编码已存在");
            }
        }
        // 更新角色
        updateById(SysRoleConvert.INSTANCE.toEntity(sysRoleSaveDTO));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        // 校验角色ID是否存在
        SysRole sysRole = getById(id);
        if(sysRole == null){
            throw new BusinessException("角色不存在");
        }
        if ("super_admin".equals(sysRole.getRoleCode())){
            throw new BusinessException("超级管理员角色不能删除");
        }
        // 校验角色下是否有用户
        Long userCount = sysPermissionMapper.countUsersByRoleId(id);
        if(userCount != null && userCount > 0){
            throw new BusinessException("该角色下有用户，无法删除");
        }
        // 删除角色
        removeById(id);
        // 删除角色下的菜单
        sysRoleMenuMapper.delete(new LambdaQueryWrapper<SysRoleMenu>().eq(SysRoleMenu::getRoleId, id));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignMenu(SysRoleMenuAssignDTO sysRoleMenuAssignDTO) {
        // 校验角色ID是否存在
        if (getById(sysRoleMenuAssignDTO.getRoleId()) == null){
            throw new BusinessException("角色不存在");
        }
        // 删除角色下的菜单
        sysRoleMenuMapper.delete(new LambdaQueryWrapper<SysRoleMenu>().eq(SysRoleMenu::getRoleId, sysRoleMenuAssignDTO.getRoleId()));
        // 校验菜单ID列表是否为空
        if (CollUtil.isEmpty(sysRoleMenuAssignDTO.getMenuIds())){
            return; //空数组 = 清空
        }
        // 校验菜单ID列表是否存在
        List<Long> menuIds = sysRoleMenuAssignDTO.getMenuIds().stream().distinct().toList();
        if (sysMenuMapper.selectBatchIds(menuIds).size() != menuIds.size()){
            throw new BusinessException("菜单列表包含不存在的项");
        }
        // 给角色分配菜单
        List<SysRoleMenu> roleMenus = menuIds.stream().map(menuId -> {
            SysRoleMenu sysRoleMenu = new SysRoleMenu();
            sysRoleMenu.setRoleId(sysRoleMenuAssignDTO.getRoleId());
            sysRoleMenu.setMenuId(menuId);
            return sysRoleMenu;
        }).toList();
        // 批量保存角色菜单
        Db.saveBatch(roleMenus);
    }

    @Override
    public List<Long> getMenuIds(Long roleId) {
        // 校验角色ID是否存在
        if (getById(roleId) == null){
            throw new BusinessException("角色不存在");
        }
        // 查询角色下的菜单ID列表
        List<Long> menuIds = sysRoleMenuMapper.selectList(new LambdaQueryWrapper<SysRoleMenu>()
                        .eq(SysRoleMenu::getRoleId, roleId))
                .stream()
                .map(SysRoleMenu::getMenuId)
                .toList();
        return menuIds;
    }
}
