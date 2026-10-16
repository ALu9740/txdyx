package com.txdyx.user.controller;

import cloud.tianai.captcha.application.vo.ImageCaptchaVO;
import cloud.tianai.captcha.common.response.ApiResponse;
import cloud.tianai.captcha.validator.common.model.dto.ImageCaptchaTrack;
import com.txdyx.common.core.Result;
import com.txdyx.user.service.CaptchaService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 行为验证码 控制器
 *
 * @author Alu
 * @date 2026-10-11
 */
@RestController
@RequestMapping("/api/captcha")
@RequiredArgsConstructor
public class CaptchaController {

    private final CaptchaService captchaService;

    /**
     * 生成验证码（文字点选）
     */
    @GetMapping("/generation")
    public ApiResponse<ImageCaptchaVO> generation() {
        return captchaService.generation();
    }

    /**
     * 校验验证码（文字点选）
     */
    @PostMapping("/check")
    public Result<Void> check (@RequestParam String id, @RequestBody ImageCaptchaTrack imageCaptchaTrack) {
        captchaService.check(id, imageCaptchaTrack);
        return Result.success();
    }
}
