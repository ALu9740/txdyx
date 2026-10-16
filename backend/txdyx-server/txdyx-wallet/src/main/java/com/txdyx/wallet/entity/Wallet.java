package com.txdyx.wallet.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.txdyx.common.core.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 钱包 实体
 *
 * @author Alu
 * @date 2026-10-16
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("wallet")
public class Wallet extends BaseEntity {

    /**
     * 用户ID（uk_user_id 唯一键）
     */
    private Long userId;

    /**
     * 可用余额
     */
    private BigDecimal balance;
}