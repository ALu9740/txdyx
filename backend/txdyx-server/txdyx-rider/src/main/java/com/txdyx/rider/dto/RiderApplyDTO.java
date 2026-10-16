package com.txdyx.rider.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 骑手申请 DTO
 *
 * @author Alu
 * @date 2026-10-16
 */
@Data
public class RiderApplyDTO {

    @NotBlank(message = "真实姓名不能为空")
    @Size(max = 64, message = "真实姓名长度不能超过64")
    private String realName;

    /**
     * 学生证照片 MinIO 路径
     */
    @NotBlank(message = "请上传学生证照片")
    @Size(max = 512, message = "照片路径过长")
    private String idCardPhoto;
}