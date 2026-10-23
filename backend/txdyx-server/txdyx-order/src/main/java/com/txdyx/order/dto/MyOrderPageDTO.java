package com.txdyx.order.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 我的订单分页 DTO（C端发单人/骑手列表共用）
 *
 * @author Alu
 * @date 2026-10-17
 */
@Data
public class MyOrderPageDTO {

    @NotNull(message = "pageNum 不能为空")
    @Min(value = 1, message = "pageNum 必须大于等于 1")
    private Long pageNum;

    @NotNull(message = "pageSize 不能为空")
    @Min(value = 1, message = "pageSize 必须大于等于 1")
    @Max(value = 100, message = "pageSize 必须小于等于 100")
    private Long pageSize;

    /**
     * 状态筛选，可选（传 null 查全部）
     */
    private Integer status;
}