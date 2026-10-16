package com.txdyx.rider.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 骑手信息 VO（C端）
 *
 * @author Alu
 * @date 2026-10-16
 */
@Data
public class RiderInfoVO {
    /**
     * 审核状态：0待审核 1通过 2驳回
     */
    private Integer auditStatus;

    /**
     * 审核备注/驳回原因
     */
    private String auditRemark;

    /**
     * 骑手状态：0正常 1禁用
     */
    private Integer status;

    /**
     * 真实姓名
     */
    private String realName;

    /**
     * 信用分
     */
    private Integer creditScore;

    /**
     * 累计接单数
     */
    private Integer acceptCount;

    /**
     * 提交申请时间
     */
    private LocalDateTime applicationTime;

    /**
     * 审核时间
     */
    private LocalDateTime auditTime;
}