package com.txdyx.user.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 签署记录分页 DTO
 *
 * @author Alu
 * @date 2026-11-13
 */
@Data
public class AdminAgreementRecordPageDTO {

    @NotNull(message = "pageNum 不能为空")
    @Min(value = 1, message = "pageNum 必须大于等于 1")
    private Long pageNum;

    @NotNull(message = "pageSize 不能为空")
    @Min(value = 1, message = "pageSize 必须大于等于 1")
    @Max(value = 100, message = "pageSize 必须小于等于 100")
    private Long pageSize;

    @NotBlank(message = "协议编码不能为空")
    private String code;

    /**
     * 不传默认当前发布版本
     */
    private String version;

}