package com.txdyx.ai.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.txdyx.common.core.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * AI 模型配置 实体
 *
 * @author Alu
 * @date 2026-11-04
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_ai_config")
public class SysAiConfig extends BaseEntity {

    /**
     * 模型标识，如 qwen-3.8-flash
     */
    private String modelName;

    /**
     * 展示名称
     */
    private String displayName;

    /**
     * 百炼 API Key
     */
    private String apiKey;

    /**
     * OpenAI 兼容端点
     */
    private String baseUrl;

    /**
     * 状态：0启用 1停用
     */
    private Integer status;

    /**
     * 是否默认模型：0否 1是
     */
    private Integer isDefault;

    /**
     * 备注
     */
    private String remark;
}