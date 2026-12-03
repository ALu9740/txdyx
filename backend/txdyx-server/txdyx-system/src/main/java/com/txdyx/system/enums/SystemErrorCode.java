package com.txdyx.system.enums;

import com.txdyx.common.core.IErrorCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 系统模块 状态码
 *
 * @author Alu
 * @date 2026-11-17
 */
@Getter
@AllArgsConstructor
public enum SystemErrorCode implements IErrorCode {

    MENU_ID_REQUIRED(2001, "菜单ID不能为空"),
    MENU_NOT_FOUND(2002, "菜单不存在"),
    MENU_PARENT_SELF(2003, "父级菜单不能是自己"),
    MENU_HAS_CHILDREN(2004, "存在子菜单，请先删除子菜单"),
    MENU_PARENT_NOT_FOUND(2005, "父菜单不存在"),
    MENU_PARENT_DESCENDANT(2006, "父级菜单不能是自己的子菜单"),
    ROLE_CODE_EXIST(2007, "角色编码已存在"),
    ROLE_ID_REQUIRED(2008, "角色ID不能为空"),
    ROLE_NOT_FOUND(2009, "角色不存在"),
    ROLE_CODE_CANNOT_MODIFIED(2010, "超级管理员角色编码禁止操作"),
    ROLE_HAS_USERS(2011, "该角色下有用户，无法删除"),
    MENU_LIST_CONTAINS_NOT_FOUND(2012, "菜单列表包含不存在的项"),
    NOTICE_NOT_FOUND(2013, "公告不存在"),
    NOTICE_TYPE_INVALID(2014, "公告类型不合法"),
    NOTICE_ID_REQUIRED(2015, "公告ID不能为空"),
    NOTICE_NOT_DRAFT(2016, "仅草稿可编辑或删除，已发布公告请使用下线"),
    OPER_LOG_EXPORT_LIMIT(2017, "导出数据量超过5万条上限，请缩小筛选范围"),
    CAPTCHA_TYPE_INVALID(2019, "验证码类型不合法"),
    MAIL_SEND_TEST_FAIL(2020, "测试邮件发送失败，请检查邮件配置"),
    ;

    private final Integer code;
    private final String message;
}
