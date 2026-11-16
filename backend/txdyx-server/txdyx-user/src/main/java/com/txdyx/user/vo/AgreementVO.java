package com.txdyx.user.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 协议 VO
 *
 * @author Alu
 * @date 2026-11-13
 */
@Data
public class AgreementVO {

    /**
     * 主键 ID
     */
    private Long id;

    /**
     * 协议编码
     */
    private String code;

    /**
     * 协议版本
     */
    private String version;

    /**
     * 协议标题
     */
    private String title;

    /**
     * 协议内容
     */
    private String content;

    /**
     * 0草稿 1已发布 2已下线
     */
    private Integer status;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
}