package com.txdyx.system.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 公告 管理列表条目 VO
 *
 * @author Alu
 * @date 2026-11-17
 */
@Data
public class AdminNoticeVO {

    /**
     * 公告 ID
     */
    private Long id;

    /**
     * 标题
     */
    private String title;

    /**
     * 公告类型
     */
    private Integer type;

    /**
     * 状态 0-草稿 1-已发布 2-已下线
     */
    private Integer status;

    /**
     * 是否置顶 0-否 1-是
     */
    private Boolean top;

    /**
     * 发布时间
     */
    private LocalDateTime publishTime;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}