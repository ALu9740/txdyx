package com.txdyx.ai.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * AI 模型配置展示（apiKey 脱敏）
 *
 * @author Alu
 * @date 2026-11-04
 */
@Data
public class AiConfigVO {

    /**
     * 主键ID
     */
    private Long id;

    /**
     * 模型标识
     */
    private String modelName;

    /**
     * 展示名称
     */
    private String displayName;

    /**
     * 脱敏后的 Key：abcd****efgh
     */
    private String apiKeyMask;

    /**
     * 兼容端点
     */
    private String baseUrl;

    /**
     * 状态
     */
    private Integer status;

    /**
     * 是否默认
     */
    private Integer isDefault;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
}