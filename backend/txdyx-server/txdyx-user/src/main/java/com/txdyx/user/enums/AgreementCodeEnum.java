package com.txdyx.user.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 协议编码
 *
 * @author Alu
 * @date 2026-11-13
 */
@Getter
@AllArgsConstructor
public enum AgreementCodeEnum {

    USER_AGREEMENT("USER_AGREEMENT", "用户服务协议"),
    PRIVACY_POLICY("PRIVACY_POLICY", "隐私政策"),
    RIDER_AGREEMENT("RIDER_AGREEMENT", "骑手服务协议");

    private final String code;
    private final String title;

    /** 按编码取枚举，取不到返回 null */
    public static AgreementCodeEnum of(String code) {
        for (AgreementCodeEnum e : values()) {
            if (e.code.equals(code)) {
                return e;
            }
        }
        return null;
    }
}