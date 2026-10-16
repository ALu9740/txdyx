package com.txdyx.dict.vo;

import lombok.Data;

/**
 * 驿站选项 VO（C端）
 *
 * @author Alu
 * @date 2026-10-16
 */
@Data
public class StationOptionVO {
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
}