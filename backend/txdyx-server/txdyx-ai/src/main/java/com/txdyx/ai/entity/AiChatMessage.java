package com.txdyx.ai.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.txdyx.common.core.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * AI 对话记录 实体
 *
 * @author Alu
 * @date 2026-11-04
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ai_chat_message")
public class AiChatMessage extends BaseEntity {

    /**
     * 用户ID，关联user.id
     */
    private Long userId;

    /**
     * 场景：SERVICE_CHAT智能客服
     */
    private String scene;

    /**
     * 角色：user用户 assistant助手
     */
    private String role;

    /**
     * 消息内容
     */
    private String content;

    /**
     * 消息来源：USER用户输入 AI模型回复 ADMIN人工回复
     */
    private String sender;
}