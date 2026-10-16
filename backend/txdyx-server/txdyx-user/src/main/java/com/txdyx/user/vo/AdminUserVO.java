package com.txdyx.user.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 管理员用户 VO
 *
 * @author Alu
 * @date 2026-10-11
 */
@Data public class AdminUserVO {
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
     * 性别
     */
    private Integer gender;
    /**
     * 宿舍房间ID
     */
    private Long dormRoomId;
    /**
     * 状态
     */
    private Integer status;
    /**
     * 角色ID
     */
    private Long roleId;
    /**
     * 角色名称
     */
    private String roleName;
    /**
     * 角色编码
     */
    private String roleCode;
    /**
     * 订单数量
     */
    private Integer orderCount;
    /**
     * 最后登录时间
     */
    private LocalDateTime lastLoginTime;
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}
