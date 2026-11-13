package com.txdyx.ai.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 客服消息展示
 *
 * @author Alu
 * @date 2026-11-04
 */
@Data
public class ChatMessageVO {

    /**
     * 角色
     */
    private String role;

    /**
     * 内容
     */
    private String content;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 消息来源：USER / AI / ADMIN（历史数据为 null 时前端按 AI 处理）
     */
    private String sender;
}