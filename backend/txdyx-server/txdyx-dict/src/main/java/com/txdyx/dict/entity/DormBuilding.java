package com.txdyx.dict.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.txdyx.common.core.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 楼栋 实体
 *
 * @author Alu
 * @date 2026-10-16
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("dorm_building")
public class DormBuilding extends BaseEntity {

    /**
     * 所属区ID
     */
    private Long areaId;

    /**
     * 楼栋号，如"3号楼"
     */
    private String name;
}