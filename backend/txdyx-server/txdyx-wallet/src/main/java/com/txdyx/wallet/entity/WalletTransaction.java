package com.txdyx.wallet.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.txdyx.common.core.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 钱包流水 实体
 *
 * @author Alu
 * @date 2026-10-16
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("wallet_transaction")
public class WalletTransaction extends BaseEntity {

    /**
     * 用户ID（谁的余额变动）
     */
    private Long userId;

    /**
     * 关联订单号（充值/提现为 NULL）
     */
    private String orderNo;

    /**
     * 类型：RECHARGE-充值/PAY-支付赏金/REFUND-退款/RELEASE-释放赏金/WITHDRAW-提现
     */
    private String type;

    /**
     * 变动金额，正数入账负数出账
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
     * 支付渠道：MOCK-模拟支付/WECHAT-微信支付/ALIPAY-支付宝支付
     */
    private String payChannel;

    /**
     * 第三方交易号（接真实支付后有值）
     */
    private String tradeNo;

    /**
     * 状态：SUCCESS-成功/FAIL-失败/PENDING-待处理
     */
    private String status;

    /**
     * 备注
     */
    private String remark;
}