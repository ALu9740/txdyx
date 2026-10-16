package com.txdyx.dict.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.txdyx.common.core.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 楼层 实体
 *
 * @author Alu
 * @date 2026-10-16
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("dorm_floor")
public class DormFloor extends BaseEntity {

    /**
     * 所属楼栋ID
     */
    private Long buildingId;

    /**
     * 楼层号，如3
     */
    private Integer floorNum;
}