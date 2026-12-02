package com.txdyx.system.controller;

import com.txdyx.common.annotation.OperLog;
import com.txdyx.common.core.Result;
import com.txdyx.common.enums.OperType;
import com.txdyx.system.dto.SysMenuSaveDTO;
import com.txdyx.system.service.SysMenuService;
import com.txdyx.system.vo.SysMenuTreeVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 系统菜单 控制器
 *
 * @author Alu
 * @date 2026-10-10
 */
@RestController
@RequestMapping("/api/admin/sys/menu")
@RequiredArgsConstructor
public class SysMenuController {

    private final SysMenuService sysMenuService;

    /**
     * 获取菜单树
     */
    @GetMapping("/menuTree")
    public Result<List<SysMenuTreeVO>> listMenuTree() {
        return Result.success(sysMenuService.listMenuTree());
    }

    /**
     * 创建菜单
     */
    @OperLog(module = "菜单管理", type = OperType.CREATE, desc = "新增菜单")
    @PostMapping("/create")
    public Result<Void> create(@Valid @RequestBody SysMenuSaveDTO sysMenuSaveDTO) {
        sysMenuService.create(sysMenuSaveDTO);
        return Result.success();
    }

    /**
     * 更新菜单
     */
    @OperLog(module = "菜单管理", type = OperType.UPDATE, desc = "更新菜单")
    @PostMapping("/update")
    public Result<Void> update(@Valid @RequestBody SysMenuSaveDTO sysMenuSaveDTO) {
        sysMenuService.update(sysMenuSaveDTO);
        return Result.success();
    }

    /**
     * 删除菜单
     */
    @OperLog(module = "菜单管理", type = OperType.DELETE, desc = "删除菜单")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        sysMenuService.delete(id);
        return Result.success();
    }

}
