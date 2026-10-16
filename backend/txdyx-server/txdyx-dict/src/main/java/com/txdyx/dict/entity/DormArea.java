package com.txdyx.dict.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.txdyx.common.core.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 宿舍区 实体
 *
 * @author Alu
 * @date 2026-10-16
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("dorm_area")
public class DormArea extends BaseEntity {

    /**
     * 区名，如"北区""南区"
     */
    private String name;
}