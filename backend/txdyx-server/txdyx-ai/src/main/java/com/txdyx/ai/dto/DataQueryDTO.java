package com.txdyx.ai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 自然语言查数 DTO
 *
 * @author Alu
 * @date 2026-11-04
 */
@Data
public class DataQueryDTO {

    @NotBlank(message = "问题不能为空")
    @Size(max = 255, message = "问题不能超过 255 字")
    private String question;
}