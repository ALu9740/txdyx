package com.txdyx.dict.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.txdyx.common.core.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 宿舍房间 实体
 *
 * @author Alu
 * @date 2026-10-16
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("dorm_room")
public class DormRoom extends BaseEntity {

    /**
     * 所属楼层ID
     */
    private Long floorId;

    /**
     * 宿舍号，如"101"
     */
    private String roomNum;
}