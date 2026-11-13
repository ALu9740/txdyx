package com.txdyx.ai.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 人工客服工单展示
 *
 * @author Alu
 * @date 2026-11-06
 */
@Data
public class ManualTicketVO {

    /**
     * 工单ID
     */
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户昵称
     */
    private String nickname;

    /**
     * 学号
     */
    private String studentNo;

    /**
     * 0待介入 1处理中 2已关闭
     */
    private Integer status;

    /**
     * 转人工时的最近一条用户诉求
     */
    private String lastRemark;

    /**
     * 处理人昵称
     */
    private String handlerName;

    /**
     * 处理学号（待介入工单为 null）
     */
    private String handlerStudentNo;

    /**
     * 处理时间
     */
    private LocalDateTime handledAt;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
}