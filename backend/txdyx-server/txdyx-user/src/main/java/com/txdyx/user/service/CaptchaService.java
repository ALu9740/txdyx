package com.txdyx.user.service;

import cloud.tianai.captcha.application.vo.ImageCaptchaVO;
import cloud.tianai.captcha.common.response.ApiResponse;
import cloud.tianai.captcha.validator.common.model.dto.ImageCaptchaTrack;

/**
 * 验证码 服务接口
 *
 * @author Alu
 * @date 2026-10-11
 */
public interface CaptchaService {
    /**
     * 生成验证码（文字点选）
     *
     * @return 验证码VO响应
     */
    ApiResponse<ImageCaptchaVO> generation();

    /**
     * 校验验证码（文字点选）
     *
     * @param id 验证码ID
     * @param imageCaptchaTrack 验证码轨迹
     */
    void check(String id, ImageCaptchaTrack imageCaptchaTrack);

    /**
     * 校验并消费人机验证凭证
     *
     * @param captchaId 验证码ID
     */
    void consumeVerified(String captchaId);
}
