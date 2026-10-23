package com.txdyx.dict.vo;

import lombok.Data;

/**
 * 宿舍链 VO（按房间反查：1区/2楼栋/3楼层/4房间）
 *
 * @author Alu
 * @date 2026-10-23
 */
@Data
public class DormChainVO {
    /**
     * 层级：1宿舍区 2楼栋 3楼层 4房间
     */
    private Integer level;
    /**
     * 节点ID
     */
    private Long id;
    /**
     * 节点名称
     */
    private String name;
}
