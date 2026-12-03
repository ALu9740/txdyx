package com.txdyx.common.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.txdyx.common.core.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 系统配置 实体（B端系统配置界面读写：邮件/验证码）
 *
 * @author Alu
 * @date 2026-12-02
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_config")
public class SysConfig extends BaseEntity {

    /**
     * 配置键（唯一），如 captcha.type / mail.host
     */
    private String configKey;

    /**
     * 配置值
     */
    private String configValue;

    /**
     * 配置说明
     */
    private String remark;
}
