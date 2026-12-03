package com.txdyx.user.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.stp.StpUtil;
import com.txdyx.common.annotation.OperLog;
import com.txdyx.common.core.PageResult;
import com.txdyx.common.core.Result;
import com.txdyx.common.enums.OperType;
import com.txdyx.user.dto.AdminAvatarAuditPageDTO;
import com.txdyx.user.dto.AdminUserPageDTO;
import com.txdyx.user.dto.AvatarBanDTO;
import com.txdyx.user.dto.UserRoleAssignDTO;
import com.txdyx.user.dto.UserStatusUpdateDTO;
import com.txdyx.user.service.UserService;
import com.txdyx.user.vo.AdminAvatarAuditVO;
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

    /**
     * 分页查询用户头像（审核列表：有头像用户 + 已封禁用户）
     */
    @SaCheckPermission("admin:user:avatar")
    @GetMapping("/avatar/page")
    public Result<PageResult<AdminAvatarAuditVO>> avatarPage(@Valid AdminAvatarAuditPageDTO dto) {
        return Result.success(userService.avatarAuditPage(dto));
    }

    /**
     * 封禁违规头像（用户头像重置为默认并反馈违规原因）
     */
    @SaCheckPermission("admin:user:avatar")
    @OperLog(module = "用户管理", type = OperType.STATUS, desc = "封禁违规头像")
    @PostMapping("/avatar/ban")
    public Result<Void> banAvatar(@Valid @RequestBody AvatarBanDTO dto) {
        userService.banAvatar(dto, currentAdminId());
        return Result.success();
    }

    /**
     * 恢复被封禁的头像（还原留存原图并清除违规标志）
     */
    @SaCheckPermission("admin:user:avatar")
    @OperLog(module = "用户管理", type = OperType.STATUS, desc = "恢复用户头像")
    @PostMapping("/avatar/{userId}/restore")
    public Result<Void> restoreAvatar(@PathVariable Long userId) {
        userService.restoreAvatar(userId, currentAdminId());
        return Result.success();
    }

    /**
     * 当前登录管理员ID
     */
    private Long currentAdminId() {
        return StpUtil.getLoginIdAsLong();
    }
}
