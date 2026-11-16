package com.txdyx.user.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 管理端签署记录统计卡
 *
 * @author Alu
 * @date 2026-11-16
 */
@Data
public class AdminAgreementRecordStatDTO {
    @NotBlank(message = "code 不能为空")
    private String code;

    /** 可选：不传 = 统计当前发布版 */
    private String version;
}
