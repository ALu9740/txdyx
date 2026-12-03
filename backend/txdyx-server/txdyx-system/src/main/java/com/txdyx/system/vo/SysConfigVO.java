package com.txdyx.system.vo;

import lombok.Data;

/**
 * 系统配置 VO（B端系统配置界面回显：邮件配置 + 验证码类型）
 *
 * @author Alu
 * @date 2026-12-02
 */
@Data
public class SysConfigVO {

    /**
     * 当前生效的邮件配置
     */
    private MailConfigVO mail;

    /**
     * 当前验证码类型：WORD_IMAGE_CLICK / SLIDER / ROTATE
     */
    private String captchaType;

    @Data
    public static class MailConfigVO {
        /**
         * SMTP 服务器
         */
        private String host;
        /**
         * SMTP 端口
         */
        private Integer port;
        /**
         * 用户名（SMTP 登录账号）
         */
        private String username;
        /**
         * SMTP 密码/授权码
         */
        private String password;
        /**
         * 发件人地址
         */
        private String from;
        /**
         * 是否启用 SSL 加密
         */
        private Boolean ssl;
    }
}
