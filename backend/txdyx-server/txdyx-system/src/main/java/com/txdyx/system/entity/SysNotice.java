package com.txdyx.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.txdyx.common.core.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 平台公告
 *
 * @author Alu
 * @date 2026-11-17
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_notice")
public class SysNotice extends BaseEntity {

    /**
     * 公告标题
     */
    private String title;

    /**
     * 类型：1系统公告 2版本更新 3活动 0其他
     */
    private Integer type;

    /**
     * 公告正文（Markdown）
     */
    private String content;

    /**
     * 状态：0草稿 1已发布 2已下线
     */
    private Integer status;

    /**
     * 是否置顶：0否 1是
     */
    private Boolean top;

    /**
     * 发布时间（首次发布时写入）
     */
    private LocalDateTime publishTime;
}