package com.txdyx.order.enums;

import com.txdyx.common.core.IErrorCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 订单模块 状态码
 *
 * @author Alu
 * @date 2026-10-17
 */
@Getter
@AllArgsConstructor
public enum OrderErrorCode implements IErrorCode {

    ORDER_NOT_FOUND(7001, "订单不存在"),
    ORDER_STATUS_ERROR(7002, "当前订单状态不允许此操作"),
    NO_PERMISSION(7003, "无权操作此订单"),
    NOT_VALID_RIDER(7004, "骑手身份无效或未通过审核"),
    STATION_INVALID(7005, "驿站不存在或已停用"),
    ROOM_INVALID(7006, "收货宿舍不存在"),
    ALREADY_TAKEN(7007, "手慢了，订单已被其他骑手接走"),
    BOUNTY_INVALID(7008, "赏金金额必须在 0.01 ~ 100.00 元之间"),
    EXPECT_TIME_INVALID(7009, "期望送达时间不能早于当前时间"),
    PHOTO_REQUIRED(7010, "请先上传照片"),
    ;

    private final Integer code;
    private final String message;
}