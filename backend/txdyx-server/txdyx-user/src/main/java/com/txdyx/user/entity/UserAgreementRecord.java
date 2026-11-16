package com.txdyx.user.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.txdyx.common.core.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 协议签署记录 实体
 *
 * @author Alu
 * @date 2026-11-13
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("user_agreement_record")
public class UserAgreementRecord extends BaseEntity {

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 协议编码
     */
    private String agreementCode;

    /**
     * 协议版本
     */
    private String agreementVersion;

    /**
     * 客户端IP
     */
    private String clientIp;
}