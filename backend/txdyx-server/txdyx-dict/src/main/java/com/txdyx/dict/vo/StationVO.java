package com.txdyx.dict.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 驿站 VO（管理端）
 *
 * @author Alu
 * @date 2026-10-16
 */
@Data
public class StationVO {
    /**
     * 主键ID
     */
    private Long id;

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
     * 排序
     */
    private Integer sortOrder;

    /**
     * 状态 0正常 1停用
     */
    private Integer status;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}