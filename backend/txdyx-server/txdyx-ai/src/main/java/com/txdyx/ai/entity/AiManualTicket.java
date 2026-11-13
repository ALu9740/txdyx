package com.txdyx.ai.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.txdyx.common.core.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 人工客服工单 实体
 *
 * @author Alu
 * @date 2026-11-06
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ai_manual_ticket")
public class AiManualTicket extends BaseEntity {

    /**
     * 用户ID，关联user.id
     */
    private Long userId;

    /**
     * 状态：0待介入 1处理中 2已关闭
     */
    private Integer status;

    /**
     * 转人工时的最近一条用户诉求
     */
    private String lastRemark;

    /**
     * 最近处理人（管理员）
     */
    private Long handledBy;

    /**
     * 最近处理时间
     */
    private LocalDateTime handledAt;
}