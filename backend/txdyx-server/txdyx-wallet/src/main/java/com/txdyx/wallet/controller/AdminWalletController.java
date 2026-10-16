package com.txdyx.wallet.controller;

import com.txdyx.common.core.PageResult;
import com.txdyx.common.core.Result;
import com.txdyx.wallet.dto.AdminTransactionPageDTO;
import com.txdyx.wallet.service.WalletService;
import com.txdyx.wallet.vo.AdminTransactionVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 钱包管理 控制器
 *
 * @author Alu
 * @date 2026-10-16
 */
@RestController
@RequestMapping("/api/admin/wallet")
@RequiredArgsConstructor
public class AdminWalletController {

    private final WalletService walletService;

    /**
     * 全量流水分页（审计）
     *
     * @param adminTransactionPageDTO 分页与筛选条件
     * @return 流水分页
     */
    @GetMapping("/transactions")
    public Result<PageResult<AdminTransactionVO>> transactions(@Valid AdminTransactionPageDTO adminTransactionPageDTO) {
        return Result.success(walletService.adminTransactions(adminTransactionPageDTO));
    }
}