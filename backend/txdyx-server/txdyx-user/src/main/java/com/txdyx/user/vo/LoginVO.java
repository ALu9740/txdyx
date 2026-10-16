package com.txdyx.user.vo;

import lombok.Data;

/**
 * 登录 VO
 *
 * @author Alu
 * @date 2026-10-11
 */
@Data
public class LoginVO {
    /**
     * 登录凭证名称
     */
    private String tokenName;

    /**
     * 登录凭证值
     */
    private String tokenValue;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 昵称
     */
    private String nickname;

    /**
     * 角色编码（用户无角色时为 null）
     */
    private String roleCode;

    /**
     * 角色名称
     */
    private String roleName;
}
