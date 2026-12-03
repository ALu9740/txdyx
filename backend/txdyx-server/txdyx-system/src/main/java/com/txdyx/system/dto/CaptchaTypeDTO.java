package com.txdyx.system.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 系统配置-验证码配置 DTO
 *
 * @author Alu
 * @date 2026-12-02
 */
@Data
public class CaptchaTypeDTO {

    /**
     * 验证码类型：WORD_IMAGE_CLICK 文字点选 / SLIDER 滑块 / ROTATE 旋转
     */
    @NotBlank(message = "验证码类型不能为空")
    private String type;
}
