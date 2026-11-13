package com.txdyx.ai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 发单助手解析 DTO
 *
 * @author Alu
 * @date 2026-11-04
 */
@Data
public class OrderAssistDTO {

    /** 用户的一句话发单描述 */
    @NotBlank(message = "发单描述不能为空")
    @Size(max = 255, message = "发单描述不能超过 255 字")
    private String text;
}