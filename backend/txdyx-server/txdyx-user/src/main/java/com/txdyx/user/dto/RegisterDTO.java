package com.txdyx.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 注册 DTO
 *
 * @author Alu
 * @date 2026-10-11
 */
@Data
public class RegisterDTO {
    @NotBlank(message = "学号不能为空")
    @Pattern(regexp = "^\\d{10}$", message = "学号格式错误")
    private String studentNo;

    @NotBlank(message = "密码不能为空")
    @Pattern(regexp = "^(?=.*[a-zA-Z])(?=.*\\d).{6,32}$", message = "密码为6-32位且需包含字母和数字")
    private String password;

    @NotBlank(message = "确认密码不能为空")
    private String confirmPassword;

    @NotBlank(message = "邮箱不能为空")
    @Email(message = "邮箱格式错误")
    @Size(max = 128, message = "邮箱长度不能超过128个字符")
    private String email;

    @NotBlank(message = "验证码不能为空")
    private String code;

    @NotBlank(message = "请先完成人机验证")
    private String captchaId;

    /** 注册勾选：已阅读并同意用户协议与隐私政策 */
    @NotNull(message = "请先阅读并同意相关协议")
    private Boolean agreed;

}
