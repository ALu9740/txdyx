package com.txdyx.wallet.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.txdyx.common.core.PageResult;
import com.txdyx.common.exception.BusinessException;
import com.txdyx.wallet.dto.AdminTransactionPageDTO;
import com.txdyx.wallet.dto.RechargeDTO;
import com.txdyx.wallet.dto.TransactionPageDTO;
import com.txdyx.wallet.dto.WithdrawDTO;
import com.txdyx.wallet.entity.Wallet;
import com.txdyx.wallet.entity.WalletTransaction;
import com.txdyx.wallet.enums.PayChannelEnum;
import com.txdyx.wallet.enums.TransactionStatusEnum;
import com.txdyx.wallet.enums.TransactionTypeEnum;
import com.txdyx.wallet.enums.WalletErrorCode;
import com.txdyx.wallet.mapper.WalletMapper;
import com.txdyx.wallet.mapper.WalletSupportMapper;
import com.txdyx.wallet.mapper.WalletTransactionMapper;
import com.txdyx.wallet.service.WalletService;
import com.txdyx.wallet.vo.AdminTransactionVO;
import com.txdyx.wallet.vo.TransactionVO;
import com.txdyx.wallet.vo.WalletVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * 钱包 服务实现
 *
 * @author Alu
 * @date 2026-10-16
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WalletServiceImpl implements WalletService {

    private final WalletMapper walletMapper;
    private final WalletTransactionMapper walletTransactionMapper;
    private final WalletSupportMapper walletSupportMapper;

    @Override
    public WalletVO myWallet() {
        // 获取当前登录用户ID
        Long userId = StpUtil.getLoginIdAsLong();
        // 查询用户钱包余额
        Wallet wallet = walletMapper.selectOne(Wrappers.<Wallet>lambdaQuery()
                .eq(Wallet::getUserId, userId));
        if (wallet == null) {
            throw new BusinessException(WalletErrorCode.WALLET_NOT_FOUND);
        }
        // 构建余额VO
        WalletVO vo = new WalletVO();
        vo.setUserId(userId);
        vo.setBalance(wallet.getBalance());
        return vo;
    }

    @Override
    public PageResult<TransactionVO> myTransactions(TransactionPageDTO dto) {
        // 获取当前登录用户ID
        Long userId = StpUtil.getLoginIdAsLong();
        // 初始化分页查询
        Page<WalletTransaction> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        // 构建查询条件
        LambdaQueryWrapper<WalletTransaction> wrapper = new LambdaQueryWrapper<WalletTransaction>()
                .eq(WalletTransaction::getUserId, userId)
                .eq(StrUtil.isNotBlank(dto.getType()), WalletTransaction::getType, dto.getType())
                .orderByDesc(WalletTransaction::getId);
        // 执行查询
        IPage<WalletTransaction> result = walletTransactionMapper.selectPage(page, wrapper);
        // 构建流水VO列表
        List<TransactionVO> records = result.getRecords().stream().map(this::toTransactionVO).toList();
        // 构建分页结果
        PageResult<TransactionVO> pageResult = PageResult.of(result.getTotal(), result.getCurrent(), result.getSize(), records);
        return pageResult;
    }

    @Override
    public WalletVO recharge(RechargeDTO rechargeDTO) {
        // MOCK 渠道直接入账；接真实支付后改为：创建 PENDING 流水 → 跳支付 → 回调入账
        return changeBalance(StpUtil.getLoginIdAsLong(), TransactionTypeEnum.RECHARGE,
                rechargeDTO.getAmount(), null, PayChannelEnum.MOCK, "模拟充值");
    }

    @Override
    public WalletVO withdraw(WithdrawDTO withdrawDTO) {
        // MOCK 渠道直接扣款出账
        return changeBalance(StpUtil.getLoginIdAsLong(), TransactionTypeEnum.WITHDRAW,
                withdrawDTO.getAmount().negate(), null, PayChannelEnum.MOCK, "模拟提现");
    }

    @Override
    public PageResult<AdminTransactionVO> adminTransactions(AdminTransactionPageDTO dto) {
        // 初始化分页查询
        Page<AdminTransactionVO> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        // 构建查询条件
        IPage<AdminTransactionVO> result = walletSupportMapper.selectTransactionPage(page, dto);
        // 构建分页结果
        PageResult<AdminTransactionVO> pageResult = PageResult.of(result.getTotal(), result.getCurrent(), result.getSize(), result.getRecords());
        return pageResult;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public WalletVO changeBalance(Long userId, TransactionTypeEnum type, BigDecimal amount, String orderNo, PayChannelEnum channel, String remark) {
        // 行锁读取钱包：FOR UPDATE 锁住该行直到事务提交，并发请求在此排队
        Wallet wallet = walletMapper.selectByUserIdForUpdate(userId);
        if (wallet == null) {
            throw new BusinessException(WalletErrorCode.WALLET_NOT_FOUND);
        }
        // 计算目标余额；出账校验余额充足（负数金额才可能触发）
        BigDecimal after = wallet.getBalance().add(amount);
        if (after.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException(WalletErrorCode.BALANCE_NOT_ENOUGH);
        }
        // 更新余额：必须用 lambdaUpdate（SET 不含 updated_at，靠 DB ON UPDATE 维护）。
        //    禁止 wallet.setBalance(after) 后 updateById(wallet)——查出的实体带旧 updatedAt，
        //    strictUpdateFill 对非 null 不填充，会导致 updated_at 冻结
        walletMapper.update(null, Wrappers.<Wallet>lambdaUpdate()
                .set(Wallet::getBalance, after)
                .eq(Wallet::getId, wallet.getId()));
        // 记流水：before/after 与本次行锁期间的余额严格一致
        WalletTransaction transaction = new WalletTransaction();
        transaction.setUserId(userId);
        transaction.setOrderNo(orderNo);
        transaction.setType(type.name());
        transaction.setAmount(amount);
        transaction.setBalanceBefore(wallet.getBalance());
        transaction.setBalanceAfter(after);
        transaction.setPayChannel(channel == null ? null : channel.name());
        transaction.setStatus(TransactionStatusEnum.SUCCESS.name());
        transaction.setRemark(remark);
        walletTransactionMapper.insert(transaction);
        // 返回新余额
        WalletVO vo = new WalletVO();
        vo.setUserId(userId);
        vo.setBalance(after);
        return vo;
    }

    /**
     * 实体转 C 端 VO
     */
    private TransactionVO toTransactionVO(WalletTransaction transaction) {
        TransactionVO vo = new TransactionVO();
        vo.setId(transaction.getId());
        vo.setType(transaction.getType());
        vo.setAmount(transaction.getAmount());
        vo.setBalanceBefore(transaction.getBalanceBefore());
        vo.setBalanceAfter(transaction.getBalanceAfter());
        vo.setOrderNo(transaction.getOrderNo());
        vo.setPayChannel(transaction.getPayChannel());
        vo.setStatus(transaction.getStatus());
        vo.setRemark(transaction.getRemark());
        vo.setCreatedAt(transaction.getCreatedAt());
        return vo;
    }
}