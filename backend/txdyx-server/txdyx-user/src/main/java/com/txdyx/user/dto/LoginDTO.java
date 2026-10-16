package com.txdyx.user.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 登录 DTO
 *
 * @author Alu
 * @date 2026-10-11
 */
@Data
public class LoginDTO {

    @NotBlank(message = "学号不能为空")
    private String studentNo;

    @NotBlank(message = "密码不能为空")
    private String password;

    @NotBlank(message = "请先完成人机验证")
    private String captchaId;
}
