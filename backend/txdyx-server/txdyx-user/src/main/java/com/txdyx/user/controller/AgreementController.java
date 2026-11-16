package com.txdyx.user.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.txdyx.common.core.Result;
import com.txdyx.user.dto.AgreementSignDTO;
import com.txdyx.user.service.AgreementService;
import com.txdyx.user.vo.AgreementBriefVO;
import com.txdyx.user.vo.AgreementVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * C 端协议：查看 / 待签检查 / 签署
 *
 * @author Alu
 * @date 2026-11-13
 */
@RestController
@RequestMapping("/api/agreement")
@RequiredArgsConstructor
public class AgreementController {

    private final AgreementService agreementService;

    /**
     * 当前发布协议全文（免登录，注册页可看）
     * */
    @GetMapping("/latest")
    public Result<AgreementVO> latest(@NotBlank String code) {
        return Result.success(agreementService.latest(code));
    }

    /**
     * 我的待签协议（登录态，空列表=不用弹窗）
     */
    @GetMapping("/pending")
    public Result<List<AgreementBriefVO>> pending() {
        return Result.success(agreementService.pendingSigns(StpUtil.getLoginIdAsLong()));
    }

    /**
     * 签署（登录态，幂等）
     */
    @PostMapping("/sign")
    public Result<Void> sign(@Valid @RequestBody AgreementSignDTO agreementSignDTO, HttpServletRequest request) {
        agreementService.sign(StpUtil.getLoginIdAsLong(), agreementSignDTO, clientIp(request));
        return Result.success();
    }

    /**
     * 优先取 X-Forwarded-For 首段（经代理），否则取直连地址
     */
    public static String clientIp(HttpServletRequest request) {
        String xff = request.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isBlank()) {
            return xff.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}