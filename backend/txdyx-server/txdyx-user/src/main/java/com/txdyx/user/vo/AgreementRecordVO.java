package com.txdyx.user.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 签署记录 VO
 *
 * @author Alu
 * @date 2026-11-13
 */
@Data
public class AgreementRecordVO {

    /**
     * 用户 ID
     */
    private Long userId;

    /**
     * 用户昵称
     */
    private String nickname;

    /**
     * 学号
     */
    private String studentNo;

    /**
     * 协议版本
     */
    private String agreementVersion;

    /**
     * 客户端 IP
     */
    private String clientIp;

    /**
     * 签署时间
     */
    private LocalDateTime signedAt;
}