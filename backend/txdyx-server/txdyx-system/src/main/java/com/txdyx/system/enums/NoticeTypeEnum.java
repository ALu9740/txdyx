package com.txdyx.system.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 公告类型
 *
 * @author Alu
 * @date 2026-11-17
 */
@Getter
@AllArgsConstructor
public enum NoticeTypeEnum {

    /**
     * 0-其他，1-系统公告，2-版本更新，3-活动
     */
    OTHER(0, "其他"),
    SYSTEM(1, "系统公告"),
    VERSION(2, "版本更新"),
    ACTIVITY(3, "活动");

    private final Integer code;
    private final String label;

    public static boolean isValid(Integer code) {
        if (code == null) {
            return false;
        }
        for (NoticeTypeEnum e : values()) {
            if (e.code.equals(code)) {
                return true;
            }
        }
        return false;
    }
}