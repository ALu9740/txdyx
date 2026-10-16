package com.txdyx.dict.enums;

import com.txdyx.common.core.IErrorCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 字典模块 状态码
 *
 * @author Alu
 * @date 2026-10-16
 */
@Getter
@AllArgsConstructor
public enum DictErrorCode implements IErrorCode {

    STATION_NOT_FOUND(6001, "驿站不存在"),
    STATION_NAME_EXISTS(6002, "驿站名称已存在"),
    STATION_HAS_ORDERS(6003, "该驿站存在关联订单，无法删除"),

    AREA_NOT_FOUND(6101, "宿舍区不存在"),
    AREA_NAME_EXISTS(6102, "该宿舍区名称已存在"),
    AREA_HAS_BUILDINGS(6103, "该宿舍区下存在楼栋，无法删除"),
    BUILDING_NOT_FOUND(6104, "楼栋不存在"),
    BUILDING_NAME_EXISTS(6105, "该楼栋号已存在"),
    BUILDING_HAS_FLOORS(6106, "该楼栋下存在楼层，无法删除"),
    FLOOR_NOT_FOUND(6107, "楼层不存在"),
    FLOOR_NUM_EXISTS(6108, "该楼层号已存在"),
    FLOOR_HAS_ROOMS(6109, "该楼层下存在宿舍，无法删除"),
    ROOM_NOT_FOUND(6110, "宿舍不存在"),
    ROOM_NUM_EXISTS(6111, "该宿舍号已存在"),
    ROOM_IN_USE(6112, "该宿舍已被用户绑定，无法删除"),
    ;

    private final Integer code;
    private final String message;
}