package com.txdyx.order.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 管理端订单分页 DTO
 *
 * @author Alu
 * @date 2026-10-17
 */
@Data
public class AdminOrderPageDTO {

    @NotNull(message = "pageNum 不能为空")
    @Min(value = 1, message = "pageNum 必须大于等于 1")
    private Long pageNum;

    @NotNull(message = "pageSize 不能为空")
    @Min(value = 1, message = "pageSize 必须大于等于 1")
    @Max(value = 100, message = "pageSize 必须小于等于 100")
    private Long pageSize;

    /**
     * 订单号/发单人学号 模糊查询，可选
     */
    private String keyword;

    /**
     * 状态筛选，可选
     */
    private Integer status;
}