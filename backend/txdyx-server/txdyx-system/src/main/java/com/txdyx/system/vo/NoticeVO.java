package com.txdyx.system.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 公告列表条目 VO
 *
 * @author Alu
 * @date 2026-11-17
 */
@Data
public class NoticeVO {

    /**
     * 公告 ID
     */
    private Long id;

    /**
     * 标题
     */
    private String title;

    /**
     * 1系统公告 2版本更新 3活动 0其他
     */
    private Integer type;

    /**
     * 是否置顶
     */
    private Boolean top;

    /**
     * 发布时间
     */
    private LocalDateTime publishTime;
}