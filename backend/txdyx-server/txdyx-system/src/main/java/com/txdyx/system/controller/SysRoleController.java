package com.txdyx.system.controller;

import com.txdyx.common.core.PageResult;
import com.txdyx.common.core.Result;
import com.txdyx.system.dto.SysRoleMenuAssignDTO;
import com.txdyx.system.dto.SysRolePageDTO;
import com.txdyx.system.dto.SysRoleSaveDTO;
import com.txdyx.system.service.SysRoleService;
import com.txdyx.system.vo.SysRoleVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 系统角色 控制器
 *
 * @author Alu
 * @date 2026-10-10
 */
@RestController
@RequestMapping("/api/admin/sys/role")
@RequiredArgsConstructor
public class SysRoleController {

    private final SysRoleService sysRoleService;

    /**
     * 分页查询系统角色
     */
    @GetMapping("/page")
    public Result<PageResult<SysRoleVO>> page(@Valid SysRolePageDTO sysRolePageDTO){
        return Result.success(sysRoleService.page(sysRolePageDTO));
    }

    /**
     * 创建系统角色
     */
    @PostMapping("/create")
    public Result<Void> create(@Valid @RequestBody SysRoleSaveDTO sysRoleSaveDTO){
        sysRoleService.create(sysRoleSaveDTO);
        return Result.success();
    }

    /**
     * 更新系统角色
     */
    @PostMapping("/update")
    public Result<Void> update(@Valid @RequestBody SysRoleSaveDTO sysRoleSaveDTO){
        sysRoleService.update(sysRoleSaveDTO);
        return Result.success();
    }

    /**
     * 删除系统角色
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id){
        sysRoleService.delete(id);
        return Result.success();
    }

    /**
     * 获取系统角色已分配的菜单ID列表
     */
    @GetMapping("/{id}/menu-ids")
    public Result<List<Long>> getMenuIds(@PathVariable Long id){
        return Result.success(sysRoleService.getMenuIds(id));
    }

    /**
     * 给系统角色分配菜单
     */
    @PutMapping("/menus")
    public Result<Void> assignMenu(@Valid @RequestBody SysRoleMenuAssignDTO sysRoleMenuAssignDTO){
        sysRoleService.assignMenu(sysRoleMenuAssignDTO);
        return Result.success();
    }
}
