package com.txdyx.user.controller;

import com.txdyx.common.annotation.OperLog;
import com.txdyx.common.core.PageResult;
import com.txdyx.common.core.Result;
import com.txdyx.common.enums.OperType;
import com.txdyx.user.dto.AdminAgreementPageDTO;
import com.txdyx.user.dto.AgreementSaveDTO;
import com.txdyx.user.service.AgreementService;
import com.txdyx.user.vo.AgreementVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端协议管理
 *
 * @author Alu
 * @date 2026-11-13
 */
@RestController
@RequestMapping("/api/admin/sys/agreement")
@RequiredArgsConstructor
public class AdminAgreementController {

    private final AgreementService agreementService;

    /**
     * 协议版本分页
     */
    @GetMapping("/page")
    public Result<PageResult<AgreementVO>> page(@Valid AdminAgreementPageDTO adminAgreementPageDTO) {
        return Result.success(agreementService.page(adminAgreementPageDTO));
    }

    /**
     * 保存草稿（id 空=新建，自动生成下一版本号）
     */
    @OperLog(module = "协议管理", type = OperType.UPDATE, desc = "保存协议草稿")
    @PostMapping("/save")
    public Result<Long> save(@Valid @RequestBody AgreementSaveDTO agreementSaveDTO) {
        return Result.success(agreementService.saveDraft(agreementSaveDTO));
    }

    /**
     * 发布新版本（同 code 旧发布版自动下线）
     */
    @OperLog(module = "协议管理", type = OperType.STATUS, desc = "发布协议版本")
    @PutMapping("/{id}/publish")
    public Result<Void> publish(@PathVariable Long id) {
        agreementService.publish(id);
        return Result.success();
    }
}