package com.txdyx.common.service;

import com.txdyx.common.constant.SysConfigConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Properties;

/**
 * 动态邮件发送器：邮件配置 DB 化（B端系统配置界面可改）
 * 优先读 sys_config（mail.*），未配置回退 application.yml spring.mail；
 * 配置变化时重建 JavaMailSender，同配置复用缓存实例
 *
 * @author Alu
 * @date 2026-12-02
 */
@Service
@RequiredArgsConstructor
public class DynamicMailSender {

    private final SysConfigService sysConfigService;

    /**
     * application.yml 默认值（环境变量占位），作为 sys_config 未配置时的回退
     */
    @Value("${spring.mail.host:}")
    private String ymlHost;

    @Value("${spring.mail.port:0}")
    private Integer ymlPort;

    @Value("${spring.mail.username:}")
    private String ymlUsername;

    @Value("${spring.mail.password:}")
    private String ymlPassword;

    @Value("${spring.mail.protocol:smtp}")
    private String ymlProtocol;

    /**
     * 缓存的邮件发送器 + 构建时的配置签名（签名变化才重建）
     */
    private volatile JavaMailSenderImpl cachedSender;
    private volatile String cachedSignature;

    /**
     * 当前生效的发件人地址（sys_config mail.from 优先，回退用户名，再回退 yml 用户名）
     */
    public String getFrom() {
        String from = effective(SysConfigConstants.KEY_MAIL_FROM, null);
        if (StringUtils.hasText(from)) {
            return from;
        }
        return effective(SysConfigConstants.KEY_MAIL_USERNAME, ymlUsername);
    }

    /**
     * 当前生效的完整邮件配置（sys_config 优先，逐项回退 yml），B端系统配置界面展示用
     */
    public MailConfig getEffectiveMailConfig() {
        return new MailConfig(
                effective(SysConfigConstants.KEY_MAIL_HOST, ymlHost),
                Integer.parseInt(effective(SysConfigConstants.KEY_MAIL_PORT, String.valueOf(ymlPort))),
                effective(SysConfigConstants.KEY_MAIL_USERNAME, ymlUsername),
                effective(SysConfigConstants.KEY_MAIL_PASSWORD, ymlPassword),
                effective(SysConfigConstants.KEY_MAIL_PROTOCOL, ymlProtocol),
                effective(SysConfigConstants.KEY_MAIL_FROM, ymlUsername));
    }

    /**
     * 邮件配置快照（host/port/username/password/protocol/from）
     */
    public record MailConfig(String host, int port, String username, String password, String protocol, String from) {
    }

    /**
     * 获取当前配置下的邮件发送器（配置无变化时复用缓存）
     */
    public JavaMailSender getSender() {
        MailConfig config = getEffectiveMailConfig();
        boolean ssl = "smtps".equalsIgnoreCase(config.protocol());
        String host = config.host();
        String portStr = String.valueOf(config.port());
        String username = config.username();
        String password = config.password();

        String signature = host + "|" + portStr + "|" + username + "|" + password + "|" + ssl;
        JavaMailSenderImpl sender = cachedSender;
        if (sender != null && signature.equals(cachedSignature)) {
            return sender;
        }
        synchronized (this) {
            // 双重检查，避免并发重复重建
            if (signature.equals(cachedSignature) && cachedSender != null) {
                return cachedSender;
            }
            JavaMailSenderImpl impl = buildSender(host, config.port(), ssl, username, password);
            cachedSender = impl;
            cachedSignature = signature;
            return impl;
        }
    }

    /**
     * 用指定配置发送一封测试邮件（不落库，用于 B端系统配置界面验证配置是否可用）
     */
    public void sendTestMail(String host, int port, boolean ssl, String username, String password, String from, String to) {
        JavaMailSenderImpl sender = buildSender(host, port, ssl, username, password);
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(StringUtils.hasText(from) ? from : username);
        message.setTo(to);
        message.setSubject("【同学带一下】邮件配置测试");
        message.setText("这是一封测试邮件，收到即说明邮件配置正确。");
        sender.send(message);
    }

    /**
     * 按参数构建邮件发送器（协议由 SSL 开关推导：true=smtps/465 SSL，false=smtp/587 STARTTLS）
     */
    private JavaMailSenderImpl buildSender(String host, int port, boolean ssl, String username, String password) {
        JavaMailSenderImpl impl = new JavaMailSenderImpl();
        impl.setHost(host);
        impl.setPort(port);
        impl.setUsername(username);
        impl.setPassword(password);
        impl.setDefaultEncoding("UTF-8");
        impl.setProtocol(ssl ? "smtps" : "smtp");
        Properties props = impl.getJavaMailProperties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.connectiontimeout", "5000");
        props.put("mail.smtp.timeout", "5000");
        props.put("mail.smtp.writetimeout", "5000");
        if (ssl || port == 465) {
            props.put("mail.smtp.ssl.enable", "true");
        } else if (port == 587) {
            props.put("mail.smtp.starttls.enable", "true");
        }
        return impl;
    }

    /**
     * sys_config 优先，未配置回退 yml 值
     */
    private String effective(String key, String ymlValue) {
        String value = sysConfigService.get(key);
        return StringUtils.hasText(value) ? value : ymlValue;
    }
}
