package com.txdyx.ai.vo;

import lombok.Data;

/**
 * 用户简要 VO
 *
 * @author Alu
 * @date 2026-11-04
 */
@Data
public class UserBriefVO {

    /**
     * 主键ID
     */
    private Long id;

    /**
     * 学号
     */
    private String studentNo;

    /**
     * 昵称
     */
    private String nickname;

    /**
     * 性别
     */
    private Integer gender;

    /**
     * 订单数量
     */
    private Integer orderCount;

    /**
     * 用户状态
     */
    private Integer status;

    /**
     * 宿舍路径
     */
    private String dormPath;
}