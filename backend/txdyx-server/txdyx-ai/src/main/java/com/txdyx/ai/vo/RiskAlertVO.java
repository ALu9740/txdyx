package com.txdyx.ai.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 风控告警展示
 *
 * @author Alu
 * @date 2026-11-04
 */
@Data
public class RiskAlertVO {

    /**
     * 主键ID
     */
    private Long id;

    /**
     * 风控告警类型
     */
    private String riskType;

    /**
     * 主体用户ID
     */
    private Long userId;

    /**
     * 主体学号
     */
    private String studentNo;

    /**
     * 主体昵称
     */
    private String nickname;

    /**
     * 关联用户ID
     */
    private Long relatedUserId;

    /**
     * 关联用户学号
     */
    private String relatedStudentNo;

    /**
     * 关联用户昵称
     */
    private String relatedNickname;

    /**
     * 风控告警详情
     */
    private String detail;

    /**
     * 风控告警指标
     */
    private String metrics;

    /**
     * 风控告警状态
     */
    private Integer status;

    /**
     * 处理备注
     */
    private String handleRemark;

    /**
     * 处理人昵称（未处理为 null）
     */
    private String handlerName;

    /**
     * 处理学号（未处理为 null）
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