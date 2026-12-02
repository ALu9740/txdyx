package com.txdyx.user.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.txdyx.common.annotation.OperLog;
import com.txdyx.common.core.PageResult;
import com.txdyx.common.core.Result;
import com.txdyx.common.enums.OperType;
import com.txdyx.user.dto.AdminUserPageDTO;
import com.txdyx.user.dto.UserRoleAssignDTO;
import com.txdyx.user.dto.UserStatusUpdateDTO;
import com.txdyx.user.service.UserService;
import com.txdyx.user.vo.AdminUserVO;
import com.txdyx.user.vo.RoleOptionVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 管理员 用户 控制器
 *
 * @author Alu
 * @date 2026-10-11
 */
@RestController
@RequestMapping("/api/admin/user")
@RequiredArgsConstructor
public class AdminUserController {

    private final UserService userService;

    /**
     * 分页查询用户列表
     */
    @SaCheckPermission("admin:user:list")
    @GetMapping("/page")
    public Result<PageResult<AdminUserVO>> page(@Valid AdminUserPageDTO adminUserPageDTO) {
        return Result.success(userService.adminPage(adminUserPageDTO));
    }

    /**
     * 更新用户状态
     */
    @SaCheckPermission("admin:user:disable")
    @OperLog(module = "用户管理", type = OperType.STATUS, desc = "禁用/启用用户")
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @Valid @RequestBody UserStatusUpdateDTO userStatusUpdateDTO) {
        userService.updateStatus(id, userStatusUpdateDTO);
        return Result.success();
    }

    /**
     * 更新用户角色
     */
    @SaCheckPermission("admin:user:assign_role")
    @OperLog(module = "用户管理", type = OperType.GRANT, desc = "分配用户角色")
    @PutMapping("/{id}/role")
    public Result<Void> assignRole(@PathVariable Long id, @Valid @RequestBody UserRoleAssignDTO userRoleAssignDTO) {
        userService.assignRole(id, userRoleAssignDTO);
        return Result.success();
    }

    /**
     * 获取角色选项
     */
    @SaCheckPermission("admin:user:assign_role")
    @GetMapping("/role-options")
    public Result<List<RoleOptionVO>> roleOptions() {
        return Result.success(userService.roleOptions());
    }
}
