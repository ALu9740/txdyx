package com.txdyx.dict.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.txdyx.common.core.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 驿站 实体
 *
 * @author Alu
 * @date 2026-10-16
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("station")
public class Station extends BaseEntity {

    /**
     * 驿站名称
     */
    private String name;

    /**
     * 类型 1校内 2校外
     */
    private Integer type;

    /**
     * 详细地址
     */
    private String address;

    /**
     * 排序权重，小的在前
     */
    private Integer sortOrder;

    /**
     * 状态 0正常 1停用
     */
    private Integer status;
}