package com.txdyx.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 邮箱验证码 DTO
 *
 * @author Alu
 * @date 2026-10-11
 */
@Data
public class EmailCodeDTO {
    @NotBlank(message = "邮箱不能为空")
    @Email(message = "邮箱格式错误")
    @Size(max = 128, message = "邮箱长度不能超过128个字符")
    private String email;

    /** 场景: register-注册 / reset-重置密码 */
    @NotBlank(message = "场景不能为空")
    @Pattern(regexp = "^(register|reset)$", message = "场景参数错误")
    private String scene;

}
