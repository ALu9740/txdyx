package com.txdyx.user.controller;

import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.stp.StpUtil;
import com.txdyx.common.core.Result;
import com.txdyx.user.dto.EmailCodeDTO;
import com.txdyx.user.dto.LoginDTO;
import com.txdyx.user.dto.RegisterDTO;
import com.txdyx.user.dto.ResetPasswordDTO;
import com.txdyx.user.service.UserService;
import com.txdyx.user.vo.LoginVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证 控制器
 *
 * @author Alu
 * @date 2026-10-11
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    /**
     * 发送邮箱验证码
     */
    @PostMapping("/send-email-code")
    public Result <Void> sendEmailCode(@Valid @RequestBody EmailCodeDTO emailCodeDTO) {
        userService.sendEmailCode(emailCodeDTO);
        return Result.success();
    }

    /**
     * 注册用户
     */
    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody RegisterDTO registerDTO, HttpServletRequest request) {
        userService.register(registerDTO, request);
        return Result.success();
    }

    /**
     * 登录用户
     */
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO loginDTO) {
        return Result.success(userService.login(loginDTO));
    }

    /**
     * 登出用户
     */
    @PostMapping("/logout")
    public Result<Void> logout() {
        try {
            StpUtil.logout();
        } catch (NotLoginException ignored) {// 过期/无效token调用也返回成功
        }
        return Result.success();
    }

    /**
     * 重置密码
     */
    @PostMapping("/reset-password")
    public Result<Void> resetPassword(@Valid @RequestBody ResetPasswordDTO resetPasswordDTO) {
        userService.resetPassword(resetPasswordDTO);
        return Result.success();
    }
}
