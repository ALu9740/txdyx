package com.txdyx.ai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * AI 模型配置保存 DTO
 *
 * @author Alu
 * @date 2026-11-04
 */
@Data
public class AiConfigSaveDTO {

    /**
     * 编辑时必传
     */
    private Long id;

    @NotBlank(message = "模型标识不能为空")
    @Size(max = 64, message = "模型标识过长")
    private String modelName;

    @NotBlank(message = "展示名称不能为空")
    @Size(max = 64, message = "展示名称过长")
    private String displayName;

    /**
     * 编辑时留空表示不修改已有 Key
     */
    @Size(max = 256, message = "API Key 过长")
    private String apiKey;

    @Size(max = 256, message = "端点过长")
    private String baseUrl;

    @Size(max = 256, message = "备注过长")
    private String remark;
}