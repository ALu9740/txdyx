package com.txdyx.rider.enums;

import com.txdyx.common.core.IErrorCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 骑手模块 状态码
 *
 * @author Alu
 * @date 2026-10-16
 */
@Getter
@AllArgsConstructor
public enum RiderErrorCode implements IErrorCode {

    RIDER_NOT_FOUND(4001, "骑手记录不存在"),
    ALREADY_APPLIED(4002, "您已提交过申请，请勿重复申请"),
    ALREADY_RIDER(4003, "您已是骑手，无需重复申请"),
    RIDER_DISABLED(4004, "您的骑手账号已被禁用，请联系管理员"),
    AUDIT_STATUS_ERROR(4005, "当前审核状态不允许此操作"),
    PHOTO_INVALID(4006, "仅支持 jpg/png 图片，大小不超过5MB"),
    ;

    private final Integer code;
    private final String message;
}