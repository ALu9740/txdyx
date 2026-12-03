package com.txdyx.user.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.txdyx.common.core.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 用户头像审核 实体（违规封禁/恢复记录）
 *
 * @author Alu
 * @date 2026-12-02
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("user_avatar_audit")
public class UserAvatarAudit extends BaseEntity {

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 封禁时留存的原头像对象名（恢复头像用）
     */
    private String avatar;

    /**
     * 封禁原因（违规说明）
     */
    private String reason;

    /**
     * 记录状态 1-封禁中 0-已恢复
     */
    private Integer status;

    /**
     * 封禁操作人（管理员）ID
     */
    private Long bannedBy;

    /**
     * 封禁时间
     */
    private LocalDateTime bannedAt;

    /**
     * 恢复操作人（管理员）ID
     */
    private Long restoredBy;

    /**
     * 恢复时间
     */
    private LocalDateTime restoredAt;
}
