package com.txdyx.ai.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.txdyx.common.core.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 风控告警 实体
 *
 * @author Alu
 * @date 2026-11-04
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_risk_alert")
public class SysRiskAlert extends BaseEntity {

    /**
     * 类型：BATCH_REGISTER / HIGH_CANCEL / FAKE_ORDER / WALLET_LOOP
     */
    private String riskType;

    /**
     * 主体用户ID
     */
    private Long userId;

    /**
     * 关联用户ID（刷单场景的另一方）
     */
    private Long relatedUserId;

    /**
     * 风险描述
     */
    private String detail;

    /**
     * 指标快照JSON
     */
    private String metrics;

    /**
     * 状态：0待处理 1已忽略 2已处置
     */
    private Integer status;

    /**
     * 处理备注
     */
    private String handleRemark;

    /**
     * 处理人（管理员）
     */
    private Long handledBy;

    /**
     * 处理时间
     */
    private LocalDateTime handledAt;
}