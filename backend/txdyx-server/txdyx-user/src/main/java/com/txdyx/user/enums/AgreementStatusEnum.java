package com.txdyx.user.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 协议状态 枚举
 *
 * @author Alu
 * @date 2026-11-13
 */
@Getter
@AllArgsConstructor
public enum AgreementStatusEnum {

    DRAFT(0, "草稿"),
    PUBLISHED(1, "已发布"),
    OFFLINE(2, "已下线");

    private final Integer code;
    private final String desc;
}