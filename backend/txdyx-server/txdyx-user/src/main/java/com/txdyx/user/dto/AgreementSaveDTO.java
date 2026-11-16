package com.txdyx.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 协议草稿保存 DTO
 *
 * @author Alu
 * @date 2026-11-13
 */
@Data
public class AgreementSaveDTO {

    /**
     * 编辑已有草稿时传，新建不传
     */
    private Long id;

    @NotBlank(message = "协议编码不能为空")
    @Pattern(regexp = "USER_AGREEMENT|PRIVACY_POLICY|RIDER_AGREEMENT", message = "协议编码不合法")
    private String code;

    @NotBlank(message = "协议标题不能为空")
    @Size(max = 128, message = "标题不能超过128字")
    private String title;

    @NotBlank(message = "协议内容不能为空")
    private String content;
}