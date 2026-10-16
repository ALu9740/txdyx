package com.txdyx.wallet.service;

import com.txdyx.common.core.PageResult;
import com.txdyx.wallet.dto.AdminTransactionPageDTO;
import com.txdyx.wallet.dto.RechargeDTO;
import com.txdyx.wallet.dto.TransactionPageDTO;
import com.txdyx.wallet.dto.WithdrawDTO;
import com.txdyx.wallet.enums.PayChannelEnum;
import com.txdyx.wallet.enums.TransactionTypeEnum;
import com.txdyx.wallet.vo.AdminTransactionVO;
import com.txdyx.wallet.vo.TransactionVO;
import com.txdyx.wallet.vo.WalletVO;

import java.math.BigDecimal;

/**
 * 钱包 服务接口
 *
 * @author Alu
 * @date 2026-10-16
 */
public interface WalletService {

    /**
     * 我的钱包
     *
     * @return 余额信息
     */
    WalletVO myWallet();

    /**
     * 我的流水分页（C端）
     *
     * @param transactionPageDTO 分页与筛选条件
     * @return 流水分页
     */
    PageResult<TransactionVO> myTransactions(TransactionPageDTO transactionPageDTO);

    /**
     * MOCK 充值
     *
     * @param rechargeDTO 充值金额
     * @return 充值后余额
     */
    WalletVO recharge(RechargeDTO rechargeDTO);

    /**
     * MOCK 提现
     *
     * @param withdrawDTO 提现金额
     * @return 提现后余额
     */
    WalletVO withdraw(WithdrawDTO withdrawDTO);

    /**
     * 管理端全量流水分页
     *
     * @param adminTransactionPageDTO 分页与筛选条件
     * @return 流水分页
     */
    PageResult<AdminTransactionVO> adminTransactions(AdminTransactionPageDTO adminTransactionPageDTO);

    /**
     * 余额变动核心方法（事务 + 行锁，并发安全）
     * order 模块将来注入本 Service 调用：PAY/RELEASE/REFUND 均走此方法
     *
     * @param userId  用户ID
     * @param type    流水类型
     * @param amount  变动金额，正数入账负数出账
     * @param orderNo 关联订单号（充值/提现传 null）
     * @param channel 支付渠道
     * @param remark  备注
     * @return 变动后余额
     */
    WalletVO changeBalance(Long userId, TransactionTypeEnum type, BigDecimal amount,
                            String orderNo, PayChannelEnum channel, String remark);
}