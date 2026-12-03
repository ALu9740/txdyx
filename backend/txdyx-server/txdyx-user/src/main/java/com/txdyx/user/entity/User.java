package com.txdyx.user.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.txdyx.common.core.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 用户 实体
 *
 * @author Alu
 * @date 2026-10-11
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("user")
public class User extends BaseEntity {

    /**
     * 学号
     */
    private String studentNo;

    /**
     * 密码
     */
    private String password;

    /**
     * 昵称
     */
    private String nickname;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 头像
     */
    private String avatar;

    /**
     * 头像状态 0-正常 1-违规封禁（头像已重置为默认）
     */
    private Integer avatarStatus;

    /**
     * 头像封禁原因（违规时反馈给用户，提示重新上传）
     */
    private String avatarBanReason;

    /**
     * 性别
     */
    private Integer gender;

    /**
     * 绑定宿舍ID
     */
    private Long dormRoomId;

    /**
     * 累计下单数
     */
    private Integer orderCount;

    /**
     * 角色ID
     */
    private Long roleId;

    /**
     * 状态 0-正常 1-禁用
     */
    private Integer status;

    /**
     * 最后登录时间
     */
    private LocalDateTime lastLoginTime;
}
