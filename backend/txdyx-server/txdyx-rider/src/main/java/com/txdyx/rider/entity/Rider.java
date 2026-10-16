package com.txdyx.rider.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.txdyx.common.core.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 骑手 实体
 *
 * @author Alu
 * @date 2026-10-16
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("rider")
public class Rider extends BaseEntity {

    /**
     * 关联用户ID
     */
    private Long userId;

    /**
     * 真实姓名（审核材料）
     */
    private String realName;

    /**
     * 学生证正面照URL（MinIO 路径）
     */
    private String idCardPhoto;

    /**
     * 信用分，默认100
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
     * 审核人ID（管理员）
     */
    private Long auditUserId;

    /**
     * 提交申请时间
     */
    private LocalDateTime applicationTime;

    /**
     * 审核时间
     */
    private LocalDateTime auditTime;

    /**
     * 审核备注/驳回原因
     */
    private String auditRemark;

    /**
     * 骑手状态：0正常 1禁用
     */
    private Integer status;
}