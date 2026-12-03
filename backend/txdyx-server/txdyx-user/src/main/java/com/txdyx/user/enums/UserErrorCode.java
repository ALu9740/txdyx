package com.txdyx.user.enums;

import com.txdyx.common.core.IErrorCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 用户模块 状态码
 *
 * @author Alu
 * @date 2026-10-11
 */
@Getter
@AllArgsConstructor
public enum UserErrorCode implements IErrorCode {

    USER_NOT_FOUND( 3001 , "用户不存在" ),
    STUDENT_NO_EXISTS( 3002 , "该学号已被注册" ),
    EMAIL_EXISTS( 3003 , "该邮箱已被注册" ),
    ACCOUNT_DISABLED( 3004 , "账号已被禁用，请联系管理员" ),
    LOGIN_FAILED( 3005 , "学号或密码错误" ),
    EMAIL_CODE_INVALID( 3006 , "验证码错误或已过期" ),
    EMAIL_CODE_TOO_FREQUENT( 3007 , "验证码发送过于频繁，请1分钟后再试" ),
    CAPTCHA_NOT_PASSED( 3008 , "请先完成人机验证" ),
    CAPTCHA_CHECK_FAILED( 3009 , "人机验证未通过，请重试" ),
    OLD_PASSWORD_ERROR( 3010 , "原密码错误" ),
    PASSWORD_NOT_MATCH( 3011 , "两次密码不一致"),
    CAPTCHA_EXPIRED( 3012 , "人机验证已过期，请重新完成验证" ),
    LOGIN_TOO_MANY_FAILURES( 3013 , "登录失败次数过多，请10分钟后再试"),
    EMAIL_CODE_SEND_FAILED( 3014 , "验证码发送失败，请稍后重试"),
    CANNOT_ASSIGN_SELF( 3015 , "不能给自己分配角色"),
    SUPER_ADMIN_ROLE_LOCKED( 3016 , "超级管理员的角色不允许修改"),
    ROLE_NOT_FOUND( 3017 , "角色不存在或已禁用"),
    DORM_ROOM_NOT_FOUND( 3018 , "宿舍不存在"),
    AGREEMENT_NOT_FOUND(3019, "协议不存在"),
    AGREEMENT_NOT_PUBLISHED(3020, "该协议版本未发布"),
    AGREEMENT_CODE_INVALID(3021, "协议编码不合法"),
    AGREEMENT_MUST_AGREE(3022, "请先阅读并同意相关协议"),
    AGREEMENT_NOT_DRAFT(3023, "仅草稿可编辑，已发布版本请新建下一版"),
    AVATAR_ALREADY_BANNED(3024, "该用户头像已封禁"),
    AVATAR_NOT_BANNED(3025, "该用户头像未被封禁"),
    AVATAR_NOT_UPLOADED(3026, "该用户未上传头像，无需封禁"),
    ;

    private final Integer code;
    private final String message;
}
