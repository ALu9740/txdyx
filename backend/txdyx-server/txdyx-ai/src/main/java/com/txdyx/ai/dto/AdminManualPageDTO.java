package com.txdyx.ai.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 管理员工单分页查询 DTO
 *
 * @author Alu
 * @date 2026-11-10
 */
@Data
public class AdminManualPageDTO {
    @NotNull(message = "pageNum 不能为空")
    @Min(value = 1, message = "pageNum 必须大于等于 1")
    private Long pageNum;

    @NotNull(message = "pageSize 不能为空")
    @Min(value = 1, message = "pageSize 必须大于等于 1")
    @Max(value = 100, message = "pageSize 必须小于等于 100")
    private Long pageSize;

    /** 用户昵称/学号 模糊查询，可选 */
    private String keyword;

    /** 处理人昵称/学号 模糊查询，可选 */
    private String handler;

    /** 工单状态：0待介入 1处理中 2已关闭，可选 */
    private Integer status;
}
