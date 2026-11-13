package com.txdyx.ai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 智能客服发送消息 DTO
 *
 * @author Alu
 * @date 2026-11-04
 */
@Data
public class ChatSendDTO {

    @NotBlank(message = "消息不能为空")
    @Size(max = 500, message = "消息不能超过 500 字")
    private String message;
}