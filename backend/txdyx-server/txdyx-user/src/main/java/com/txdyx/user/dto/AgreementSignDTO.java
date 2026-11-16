package com.txdyx.user.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 协议签署 DTO
 *
 * @author Alu
 * @date 2026-11-13
 */
@Data
public class AgreementSignDTO {

    @NotBlank(message = "协议编码不能为空")
    private String code;

    @NotBlank(message = "协议版本不能为空")
    private String version;
}