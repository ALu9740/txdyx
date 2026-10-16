package com.txdyx.wallet.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 钱包流水 VO（管理端）
 *
 * @author Alu
 * @date 2026-10-16
 */
@Data
public class AdminTransactionVO {
    /**
     * 主键ID
     */
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 学号（联表 user）
     */
    private String studentNo;

    /**
     * 昵称（联表 user）
     */
    private String nickname;

    /**
     * 关联订单号（充值/提现为空）
     */
    private String orderNo;

    /**
     * 类型：RECHARGE/PAY/REFUND/RELEASE/WITHDRAW
     */
    private String type;

    /**
     * 变动金额，正入负出
     */
    private BigDecimal amount;

    /**
     * 变动前余额
     */
    private BigDecimal balanceBefore;

    /**
     * 变动后余额
     */
    private BigDecimal balanceAfter;

    /**
     * 支付渠道
     */
    private String payChannel;

    /**
     * 交易号（充值/提现为空）
     */
    private String tradeNo;

    /**
     * 状态：SUCCESS/FAILED
     */
    private String status;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
}