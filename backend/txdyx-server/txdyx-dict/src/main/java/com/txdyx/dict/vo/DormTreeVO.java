package com.txdyx.dict.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 宿舍树节点 VO（管理端）
 *
 * @author Alu
 * @date 2026-10-16
 */
@Data
public class DormTreeVO {
    public static final String LEVEL_AREA = "AREA";
    public static final String LEVEL_BUILDING = "BUILDING";
    public static final String LEVEL_FLOOR = "FLOOR";
    public static final String LEVEL_ROOM = "ROOM";

    /**
     * 主键ID
     */
    private Long id;

    /**
     * 统一展示名
     */
    private String name;

    /**
     * 层级 AREA/BUILDING/FLOOR/ROOM
     */
    private String level;

    /**
     * 下级节点
     */
    private List<DormTreeVO> children = new ArrayList<>();
}