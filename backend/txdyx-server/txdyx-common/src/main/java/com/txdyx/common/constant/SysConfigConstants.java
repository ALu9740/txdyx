package com.txdyx.common.constant;

import java.util.List;

/**
 * 系统配置键常量（sys_config 表 config_key 约定）
 *
 * @author Alu
 * @date 2026-12-02
 */
public final class SysConfigConstants {

    private SysConfigConstants() {
    }

    /* ===== 验证码配置 ===== */

    /**
     * C端人机验证码类型
     */
    public static final String KEY_CAPTCHA_TYPE = "captcha.type";

    /**
     * 文字点选验证码
     */
    public static final String CAPTCHA_TYPE_WORD_CLICK = "WORD_IMAGE_CLICK";

    /**
     * 滑块验证码
     */
    public static final String CAPTCHA_TYPE_SLIDER = "SLIDER";

    /**
     * 旋转验证码
     */
    public static final String CAPTCHA_TYPE_ROTATE = "ROTATE";

    /**
     * 允许配置的验证码类型
     */
    public static final List<String> CAPTCHA_TYPES =
            List.of(CAPTCHA_TYPE_WORD_CLICK, CAPTCHA_TYPE_SLIDER, CAPTCHA_TYPE_ROTATE);

    /**
     * 验证码类型默认值
     */
    public static final String DEFAULT_CAPTCHA_TYPE = CAPTCHA_TYPE_WORD_CLICK;

    /* ===== 邮件配置（未配置时回退 application.yml spring.mail） ===== */

    /**
     * SMTP 服务器
     */
    public static final String KEY_MAIL_HOST = "mail.host";

    /**
     * SMTP 端口
     */
    public static final String KEY_MAIL_PORT = "mail.port";

    /**
     * 用户名（SMTP 登录账号）
     */
    public static final String KEY_MAIL_USERNAME = "mail.username";

    /**
     * SMTP 密码/授权码
     */
    public static final String KEY_MAIL_PASSWORD = "mail.password";

    /**
     * 发件人地址（通常与用户名一致；未配置回退用户名）
     */
    public static final String KEY_MAIL_FROM = "mail.from";

    /**
     * 协议 smtp / smtps（由前端 SSL 开关推导：开=smtps，关=smtp）
     */
    public static final String KEY_MAIL_PROTOCOL = "mail.protocol";
}
