package com.txdyx.user.service.impl;

import cloud.tianai.captcha.application.ImageCaptchaApplication;
import cloud.tianai.captcha.application.vo.ImageCaptchaVO;
import cloud.tianai.captcha.common.response.ApiResponse;
import cloud.tianai.captcha.validator.common.model.dto.ImageCaptchaTrack;
import com.txdyx.common.exception.BusinessException;
import com.txdyx.common.service.SysConfigService;
import com.txdyx.common.util.RedisUtils;
import com.txdyx.user.enums.UserErrorCode;
import com.txdyx.user.service.CaptchaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;

/**
 * 验证码 服务实现
 *
 * @author Alu
 * @date 2026-10-11
 */
@Service
@RequiredArgsConstructor
public class CaptchaServiceImpl implements CaptchaService {


    private static final String CAPTCHA_VERIFIED_PREFIX = "txdyx:captcha:verified:" ;
    private static final Duration CAPTCHA_VERIFIED_TIMEOUT = Duration.ofMinutes(10); // 10分钟过期

    private final ImageCaptchaApplication imageCaptchaApplication;
    private final RedisUtils redisUtils;
    private final SysConfigService sysConfigService;

    @Override
    public ApiResponse<ImageCaptchaVO> generation() {
        // 验证码类型由 B端系统配置决定（文字点选/滑块/旋转），未配置回退文字点选
        String captchaType = sysConfigService.getCaptchaType();
        return imageCaptchaApplication.generateCaptcha(captchaType);
    }

    @Override
    public void check (String id, ImageCaptchaTrack imageCaptchaTrack) {
        // 校验验证码
        ApiResponse<?> response = imageCaptchaApplication.matching(id, imageCaptchaTrack);
        if (response == null || !response.isSuccess()) {
            throw new BusinessException(UserErrorCode.CAPTCHA_CHECK_FAILED);
        }
        // 校验通过发放一次性凭证，业务提交时校验并删除
        redisUtils.set(CAPTCHA_VERIFIED_PREFIX + id, "1" , CAPTCHA_VERIFIED_TIMEOUT);
    }

    @Override
    public void consumeVerified(String captchaId) {
        if (!Boolean.TRUE.equals(redisUtils.delete(CAPTCHA_VERIFIED_PREFIX + captchaId))) {
            throw new BusinessException(UserErrorCode.CAPTCHA_EXPIRED);
        }
    }
}
