package com.txdyx.order.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 订单照片提交 DTO（type 由接口路径区分，1取件照 2送达照）
 *
 * @author Alu
 * @date 2026-10-17
 */
@Data
public class OrderPhotoDTO {

    @NotBlank(message = "照片不能为空")
    @Size(max = 512, message = "照片路径过长")
    private String url;
}