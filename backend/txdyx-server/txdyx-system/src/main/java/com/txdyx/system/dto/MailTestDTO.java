package com.txdyx.system.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 系统配置-测试邮件 DTO（用当前表单配置发送一封测试邮件，不落库）
 *
 * @author Alu
 * @date 2026-12-02
 */
@Data
public class MailTestDTO {

    /**
     * SMTP 服务器
     */
    @NotBlank(message = "SMTP 服务器不能为空")
    private String host;

    /**
     * SMTP 端口
     */
    @NotNull(message = "SMTP 端口不能为空")
    @Min(value = 1, message = "SMTP 端口不合法")
    @Max(value = 65535, message = "SMTP 端口不合法")
    private Integer port;

    /**
     * 用户名（SMTP 登录账号）
     */
    @NotBlank(message = "用户名不能为空")
    private String username;

    /**
     * SMTP 密码/授权码
     */
    @NotBlank(message = "测试邮件需填写密码/授权码")
    private String password;

    /**
     * 发件人地址（未填默认取用户名）
     */
    private String from;

    /**
     * 是否启用 SSL 加密
     */
    @NotNull(message = "SSL 开关不能为空")
    private Boolean ssl;

    /**
     * 收件邮箱
     */
    @NotBlank(message = "收件邮箱不能为空")
    private String to;
}
