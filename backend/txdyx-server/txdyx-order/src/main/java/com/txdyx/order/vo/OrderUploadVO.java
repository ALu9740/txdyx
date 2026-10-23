package com.txdyx.order.vo;

import lombok.Data;

/**
 * 订单照片上传返回 VO
 *
 * @author Alu
 * @date 2026-10-17
 */
@Data
public class OrderUploadVO {

    /**
     * MinIO objectName（提交流转接口用）
     */
    private String objectName;

    /**
     * 预览 URL（前端即时预览用）
     */
    private String previewUrl;
}