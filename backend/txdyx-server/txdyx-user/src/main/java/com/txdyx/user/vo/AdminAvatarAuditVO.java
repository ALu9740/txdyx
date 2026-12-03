package com.txdyx.user.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 管理员头像审核 VO（B端头像管理列表）
 *
 * @author Alu
 * @date 2026-12-02
 */
@Data
public class AdminAvatarAuditVO {
    /**
     * 用户ID
     */
    private Long userId;
    /**
     * 学号
     */
    private String studentNo;
    /**
     * 昵称
     */
    private String nickname;
    /**
     * 头像URL（封禁行显示留存的原头像）
     */
    private String avatarUrl;
    /**
     * 头像状态 0-正常 1-已封禁
     */
    private Integer avatarStatus;
    /**
     * 封禁原因
     */
    private String reason;
    /**
     * 封禁时间
     */
    private LocalDateTime bannedAt;
}
