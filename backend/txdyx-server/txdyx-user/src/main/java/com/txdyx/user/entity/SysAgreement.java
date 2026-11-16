package com.txdyx.user.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.txdyx.common.core.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * 平台协议 实体
 *
 * @author Alu
 * @date 2026-11-13
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_agreement")
public class SysAgreement extends BaseEntity {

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

    /**
     * 协议内容
     */
    private String content;

    /**
     * 协议状态: 0草稿 1已发布 2已下线
     */
    private Integer status;
}