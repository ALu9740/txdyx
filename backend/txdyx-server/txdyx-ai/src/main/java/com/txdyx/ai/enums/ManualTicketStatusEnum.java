package com.txdyx.ai.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 人工客服工单状态
 *
 * @author Alu
 * @date 2026-11-06
 */
@Getter
@AllArgsConstructor
public enum ManualTicketStatusEnum {

    PENDING(0, "待介入"),
    PROCESSING(1, "处理中"),
    CLOSED(2, "已关闭"),
    ;

    private final Integer code;

    private final String text;
}