package com.txdyx.user.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户信息 VO
 *
 * @author Alu
 * @date 2026-10-11
 */
@Data
public class UserInfoVO {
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
     * 邮箱
     */
    private String email;
    /**
     * 头像URL
     */
    private String avatarUrl;
    /**
     * 性别
     */
    private Integer gender;
    /**
     * 宿舍房间ID
     */
    private Long dormRoomId;
    /**
     * 订单数量
     */
    private Integer orderCount;
    /**
     * 状态
     */
    private Integer status;

    /**
     * 宿舍完整路径，如：八区 九栋 1层 101
     */
    private String dormPath;
}
