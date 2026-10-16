package com.txdyx.user.controller;

import com.txdyx.common.core.Result;
import com.txdyx.user.dto.ChangePasswordDTO;
import com.txdyx.user.dto.ProfileUpdateDTO;
import com.txdyx.user.service.UserService;
import com.txdyx.user.vo.UserInfoVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 用户 控制器
 *
 * @author Alu
 * @date 2026-10-11
 */
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    /**
     * 获取用户个人信息
     */
    @GetMapping("/me")
    public Result<UserInfoVO> getInfo () {
        return Result.success(userService.getInfo());
    }

    /**
     * 更新用户个人信息
     */
    @PutMapping("/me")
    public Result <Void> updateProfile (@Valid @RequestBody ProfileUpdateDTO profileUpdateDTO) {
        userService.updateProfile(profileUpdateDTO);
        return Result.success();
    }

    /**
     * 上传头像，返回预签名访问URL
     *
     * @param file 头像文件上传参数
     * @return 头像预签名访问URL
     */
    @PostMapping("/me/avatar")
    public Result <String> updateAvatar (@RequestParam("file") MultipartFile file) {
        return Result.success(userService.updateAvatar(file));
    }

    /**
     * 更新用户密码
     *
     * @param changePasswordDTO 更新密码DTO
     * @return 更新密码结果
     */
    @PutMapping("/me/password")
    public Result <Void> changePassword ( @Valid @RequestBody ChangePasswordDTO changePasswordDTO) {
        userService.changePassword(changePasswordDTO);
        return Result.success();
    }
}
