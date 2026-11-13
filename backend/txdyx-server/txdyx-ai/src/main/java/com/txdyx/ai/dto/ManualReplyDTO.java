package com.txdyx.ai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 人工客服回复入参
 *
 * @author Alu
 * @date 2026-11-06
 */
@Data
public class ManualReplyDTO {

    @NotBlank(message = "回复内容不能为空")
    @Size(max = 500, message = "回复内容不能超过 500 字")
    private String content;
}