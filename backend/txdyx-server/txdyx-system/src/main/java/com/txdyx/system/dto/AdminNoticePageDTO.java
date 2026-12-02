package com.txdyx.system.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 公告 管理分页 DTO
 *
 * @author Alu
 * @date 2026-11-17
 */
@Data
public class AdminNoticePageDTO {

    @NotNull(message = "页码不能为空")
    @Min(value = 1, message = "页码最小为 1")
    private Long pageNum;

    @NotNull(message = "每页条数不能为空")
    @Min(value = 1, message = "每页条数最小为 1")
    @Max(value = 100, message = "每页条数最大为 100")
    private Long pageSize;

    /**
     * 标题模糊
     */
    private String keyword;

    /**
     * 类型筛选，不传查全部
     */
    private Integer type;

    /**
     * 状态筛选，不传查全部
     */
    private Integer status;
}