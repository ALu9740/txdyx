package com.txdyx.system.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 公告详情 VO
 *
 * @author Alu
 * @date 2026-11-17
 */
@Data
public class NoticeDetailVO {

    /**
     * 公告 ID
     */
    private Long id;

    /**
     * 公告标题
     */
    private String title;

    /**
     * 公告类型
     */
    private Integer type;

    /**
     * 公告内容
     */
    private String content;

    /**
     * 发布时间
     */
    private LocalDateTime publishTime;
}