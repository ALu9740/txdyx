package com.txdyx.wallet.controller;

import com.txdyx.common.core.PageResult;
import com.txdyx.common.core.Result;
import com.txdyx.wallet.dto.RechargeDTO;
import com.txdyx.wallet.dto.TransactionPageDTO;
import com.txdyx.wallet.dto.WithdrawDTO;
import com.txdyx.wallet.service.WalletService;
import com.txdyx.wallet.vo.TransactionVO;
import com.txdyx.wallet.vo.WalletVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 钱包 控制器
 *
 * @author Alu
 * @date 2026-10-16
 */
@RestController
@RequestMapping("/api/wallet")
@RequiredArgsConstructor
public class WalletController {

    private final WalletService walletService;

    /**
     * 我的钱包
     */
    @GetMapping("/me")
    public Result<WalletVO> myWallet() {
        return Result.success(walletService.myWallet());
    }

    /**
     * 我的流水分页
     *
     * @param transactionPageDTO 分页与筛选条件
     * @return 流水分页
     */
    @GetMapping("/transactions")
    public Result<PageResult<TransactionVO>> myTransactions(@Valid TransactionPageDTO transactionPageDTO) {
        return Result.success(walletService.myTransactions(transactionPageDTO));
    }

    /**
     * 充值（MOCK 渠道）
     *
     * @param rechargeDTO 充值金额
     * @return 充值后余额
     */
    @PostMapping("/recharge")
    public Result<WalletVO> recharge(@Valid @RequestBody RechargeDTO rechargeDTO) {
        return Result.success(walletService.recharge(rechargeDTO));
    }

    /**
     * 提现（MOCK 渠道）
     *
     * @param withdrawDTO 提现金额
     * @return 提现后余额
     */
    @PostMapping("/withdraw")
    public Result<WalletVO> withdraw(@Valid @RequestBody WithdrawDTO withdrawDTO) {
        return Result.success(walletService.withdraw(withdrawDTO));
    }
}