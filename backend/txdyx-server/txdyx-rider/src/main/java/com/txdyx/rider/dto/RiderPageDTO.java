package com.txdyx.rider.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 骑手分页查询 DTO
 *
 * @author Alu
 * @date 2026-10-16
 */
@Data
public class RiderPageDTO {
    @NotNull(message = "pageNum 不能为空")
    @Min(value = 1, message = "pageNum 必须大于等于 1")
    private Long pageNum;

    @NotNull(message = "pageSize 不能为空")
    @Min(value = 1, message = "pageSize 必须大于等于 1")
    @Max(value = 100, message = "pageSize 必须小于等于 100")
    private Long pageSize;

    /**
     * 姓名/学号/昵称 模糊查询
     */
    private String keyword;

    /**
     * 审核状态：0待审核 1通过 2驳回（null=全部）
     */
    private Integer auditStatus;

    /**
     * 骑手状态：0正常 1禁用（null=全部）
     */
    private Integer status;
}