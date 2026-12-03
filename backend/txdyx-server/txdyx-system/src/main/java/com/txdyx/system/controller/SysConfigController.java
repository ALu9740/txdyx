package com.txdyx.system.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.txdyx.common.annotation.OperLog;
import com.txdyx.common.constant.SysConfigConstants;
import com.txdyx.common.core.Result;
import com.txdyx.common.enums.OperType;
import com.txdyx.common.service.DynamicMailSender;
import com.txdyx.common.service.SysConfigService;
import com.txdyx.system.dto.CaptchaTypeDTO;
import com.txdyx.system.dto.MailConfigDTO;
import com.txdyx.system.dto.MailTestDTO;
import com.txdyx.system.enums.SystemErrorCode;
import com.txdyx.common.exception.BusinessException;
import com.txdyx.system.vo.SysConfigVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

/**
 * 系统配置 控制器（B端系统设置-系统配置：邮件配置 / 验证码配置）
 *
 * @author Alu
 * @date 2026-12-02
 */
@RestController
@RequestMapping("/api/admin/sys/config")
@RequiredArgsConstructor
public class SysConfigController {

    private final SysConfigService sysConfigService;
    private final DynamicMailSender dynamicMailSender;

    /**
     * 查询系统配置（邮件配置回显当前生效值：sys_config 优先，未配置回退 application.yml）
     */
    @SaCheckPermission("admin:system:config")
    @GetMapping
    public Result<SysConfigVO> get() {
        SysConfigVO vo = new SysConfigVO();
        DynamicMailSender.MailConfig mail = dynamicMailSender.getEffectiveMailConfig();
        SysConfigVO.MailConfigVO mailVO = new SysConfigVO.MailConfigVO();
        mailVO.setHost(mail.host());
        mailVO.setPort(mail.port());
        mailVO.setUsername(mail.username());
        // 密码不回传真实值，避免泄露；留空表示前端保持原密码
        mailVO.setPassword("");
        mailVO.setFrom(mail.from());
        mailVO.setSsl("smtps".equalsIgnoreCase(mail.protocol()));
        vo.setMail(mailVO);
        vo.setCaptchaType(sysConfigService.getCaptchaType());
        return Result.success(vo);
    }

    /**
     * 保存邮件配置（写 sys_config，动态邮件发送器按新配置生效）
     */
    @SaCheckPermission("admin:system:config")
    @OperLog(module = "系统配置", type = OperType.UPDATE, desc = "修改邮件配置")
    @PostMapping("/mail")
    public Result<Void> saveMail(@Valid @RequestBody MailConfigDTO dto) {
        String protocol = Boolean.TRUE.equals(dto.getSsl()) ? "smtps" : "smtp";
        sysConfigService.put(SysConfigConstants.KEY_MAIL_HOST, dto.getHost().trim(), "SMTP 服务器");
        sysConfigService.put(SysConfigConstants.KEY_MAIL_PORT, String.valueOf(dto.getPort()), "SMTP 端口");
        sysConfigService.put(SysConfigConstants.KEY_MAIL_USERNAME, dto.getUsername().trim(), "SMTP 用户名");
        // 密码留空表示不修改，保持原密码
        if (StringUtils.hasText(dto.getPassword())) {
            sysConfigService.put(SysConfigConstants.KEY_MAIL_PASSWORD, dto.getPassword(), "SMTP 密码/授权码");
        }
        sysConfigService.put(SysConfigConstants.KEY_MAIL_FROM, StringUtils.hasText(dto.getFrom()) ? dto.getFrom().trim() : dto.getUsername().trim(), "发件人地址");
        sysConfigService.put(SysConfigConstants.KEY_MAIL_PROTOCOL, protocol, "邮件协议（SSL 开关推导）");
        return Result.success();
    }

    /**
     * 发送测试邮件（用当前表单配置，不落库，验证邮件配置是否可行）
     */
    @SaCheckPermission("admin:system:config")
    @OperLog(module = "系统配置", type = OperType.OTHER, desc = "发送测试邮件")
    @PostMapping("/mail/test")
    public Result<Void> testMail(@Valid @RequestBody MailTestDTO dto) {
        try {
            dynamicMailSender.sendTestMail(
                    dto.getHost().trim(),
                    dto.getPort(),
                    Boolean.TRUE.equals(dto.getSsl()),
                    dto.getUsername().trim(),
                    dto.getPassword(),
                    dto.getFrom(),
                    dto.getTo().trim());
            return Result.success();
        } catch (Exception e) {
            throw new BusinessException(SystemErrorCode.MAIL_SEND_TEST_FAIL);
        }
    }

    /**
     * 保存验证码类型（文字点选 / 滑块 / 旋转，C端登录注册即时生效）
     */
    @SaCheckPermission("admin:system:config")
    @OperLog(module = "系统配置", type = OperType.UPDATE, desc = "切换验证码类型")
    @PostMapping("/captcha")
    public Result<Void> saveCaptcha(@Valid @RequestBody CaptchaTypeDTO dto) {
        if (!SysConfigConstants.CAPTCHA_TYPES.contains(dto.getType())) {
            throw new BusinessException(SystemErrorCode.CAPTCHA_TYPE_INVALID);
        }
        sysConfigService.put(SysConfigConstants.KEY_CAPTCHA_TYPE, dto.getType(), "C端人机验证码类型");
        return Result.success();
    }
}
