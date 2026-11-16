package com.txdyx.user.controller;

import com.txdyx.common.core.PageResult;
import com.txdyx.common.core.Result;
import com.txdyx.user.dto.AdminAgreementRecordPageDTO;
import com.txdyx.user.dto.AdminAgreementRecordStatDTO;
import com.txdyx.user.service.AgreementService;
import com.txdyx.user.vo.AgreementRecordVO;
import com.txdyx.user.vo.AgreementStatVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端签署记录（三角色）：名单分页 + 统计
 *
 * @author Alu
 * @date 2026-11-13
 */
@RestController
@RequestMapping("/api/admin/agreement")
@RequiredArgsConstructor
public class AdminAgreementRecordController {

    private final AgreementService agreementService;

    /**
     * 签署名单分页（version 不传=当前发布版）
     */
    @GetMapping("/records")
    public Result<PageResult<AgreementRecordVO>> records(@Valid AdminAgreementRecordPageDTO adminAgreementRecordPageDTO) {
        return Result.success(agreementService.recordPage(adminAgreementRecordPageDTO));
    }

    /**
     * 签署统计卡：应签 / 已签 / 签署率
     */
    @GetMapping("/stat")
    public Result<AgreementStatVO> stat(@Valid AdminAgreementRecordStatDTO adminAgreementRecordStatDTO) {
        return Result.success(agreementService.stat(adminAgreementRecordStatDTO));
    }
}