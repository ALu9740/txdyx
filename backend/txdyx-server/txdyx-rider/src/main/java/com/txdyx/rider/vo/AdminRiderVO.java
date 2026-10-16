package com.txdyx.rider.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 骑手管理列表 VO
 *
 * @author Alu
 * @date 2026-10-16
 */
@Data
public class AdminRiderVO {
    /**
     * 主键ID
     */
    private Long id;

    /**
     * 关联用户ID
     */
    private Long userId;

    /**
     * 用户昵称（联表 user）
     */
    private String nickname;

    /**
     * 学号（联表 user）
     */
    private String studentNo;

    /**
     * 真实姓名
     */
    private String realName;

    /**
     * 学生证照片预览URL
     */
    private String idCardPhoto;

    /**
     * 信誉分
     */
    private Integer creditScore;

    /**
     * 累计接单数
     */
    private Integer acceptCount;

    /**
     * 审核状态：0待审核 1通过 2驳回
     */
    private Integer auditStatus;

    /**
     * 审核人姓名（联表 user）
     */
    private String auditUserName;

    /**
     * 审核备注
     */
    private String auditRemark;

    /**
     * 提交申请时间
     */
    private LocalDateTime applicationTime;

    /**
     * 审核时间
     */
    private LocalDateTime auditTime;

    /**
     * 骑手状态：0正常 1禁用
     */
    private Integer status;
}