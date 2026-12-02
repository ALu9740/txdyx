package com.txdyx.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 操作日志类型
 *
 * @author Alu
 * @date 2026-12-02
 */
@Getter
@AllArgsConstructor
public enum OperType {

    OTHER(0, "其他"),
    CREATE(1, "新增"),
    UPDATE(2, "修改"),
    DELETE(3, "删除"),
    AUDIT(4, "审核"),
    STATUS(5, "状态流转"),
    GRANT(6, "权限分配"),
    EXPORT(7, "导出"),
    ;

    private final Integer code;

    private final String label;

    /**
     * 按 code 取枚举，取不到返回 null
     */
    public static OperType of(Integer code) {
        if (code == null) {
            return null;
        }
        for (OperType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        return null;
    }
}
