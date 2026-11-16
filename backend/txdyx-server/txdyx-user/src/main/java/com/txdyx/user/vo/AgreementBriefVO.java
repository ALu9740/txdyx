package com.txdyx.user.vo;

import lombok.Data;

/**
 * 待签署协议精简 VO
 *
 * @author Alu
 * @date 2026-11-13
 */
@Data
public class AgreementBriefVO {

    /**
     * 协议编码
     */
    private String code;

    /**
     * 协议版本
     */
    private String version;

    /**
     * 协议标题
     */
    private String title;
}