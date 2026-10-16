package com.txdyx.system.controller;

import com.txdyx.common.core.Result;
import com.txdyx.system.service.SysMenuService;
import com.txdyx.system.vo.SysMenuTreeVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 当前用户菜单 控制器
 *
 * @author Alu
 * @date 2026-10-13
 */
@RestController
@RequestMapping("/api/menu")
@RequiredArgsConstructor
public class SysMyMenuController {

    private final SysMenuService sysMenuService;

    /**
     * 当前登录用户的可见菜单树
     */
    @GetMapping("/my")
    public Result<List<SysMenuTreeVO>> myTree() {
        return Result.success(sysMenuService.myTree());
    }
}