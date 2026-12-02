package com.txdyx.system.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 公告状态：草稿 → 已发布 → 已下线（可重新发布）
 *
 * @author Alu
 * @date 2026-11-17
 */
@Getter
@AllArgsConstructor
public enum NoticeStatusEnum {

    /**
     * 0-草稿,1-已发布,2-已下线
     */
    DRAFT(0),
    PUBLISHED(1),
    OFFLINE(2);

    private final Integer code;
}