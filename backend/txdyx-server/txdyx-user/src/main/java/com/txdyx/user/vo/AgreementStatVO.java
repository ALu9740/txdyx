package com.txdyx.user.vo;

import lombok.Data;

/**
 * 协议签署统计 VO
 *
 * @author Alu
 * @date 2026-11-13
 */
@Data
public class AgreementStatVO {

    /**
     * 协议编码
     */
    private String code;

    /**
     * 协议标题
     */
    private String title;

    /**
     * 统计版本（未传 version 时为当前发布版；无发布版取最新版）
     */
    private String version;

    /**
     * 应签人数
     */
    private Long requiredCount;

    /**
     * 已签人数
     */
    private Long signedCount;

    /**
     * 签署率 0~1
     */
    private Double signRate;
}