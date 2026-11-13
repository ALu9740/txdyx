package com.txdyx.ai.vo;

import lombok.Data;

/**
 * 宿舍四级选项 VO
 *
 * @author Alu
 * @date 2026-11-04
 */
@Data
public class DormOptionVO {
    /**
     * 区域ID
     */
    private Long areaId;

    /**
     * 区域名称
     */
    private String areaName;

    /**
     * 楼栋ID
     */
    private Long buildingId;

    /**
     * 楼栋名称
     */
    private String buildingName;

    /**
     * 楼层ID
     */
       private Long floorId;

    /**
     * 楼层编号
     */
    private Integer floorNum;

    /**
     * 房间ID
     */
    private Long roomId;

    /**
     * 房间编号
     */
    private String roomNum;
}