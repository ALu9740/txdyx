package com.txdyx.rider.vo;

import lombok.Data;

/**
 * 文件上传返回 VO
 *
 * @author Alu
 * @date 2026-10-16
 */
@Data
public class RiderUploadVO {
    /**
     * MinIO objectName（申请时提交此值）
     */
    private String objectName;

    /**
     * 预览URL（前端立即展示用）
     */
    private String previewUrl;
}