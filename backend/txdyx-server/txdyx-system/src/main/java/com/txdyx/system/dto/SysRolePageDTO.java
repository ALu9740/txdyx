package com.txdyx.system.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 系统角色 分页查询 DTO
 *
 * @author Alu
 * @date 2026-10-10
 */
@Data
public class SysRolePageDTO {

    @NotNull(message = "pageNum 不能为空")
    @Min(value = 1, message = "pageNum 必须大于等于 1")
    private Long pageNum = 1L;

    @NotNull(message = "pageSize 不能为空")
    @Min(value = 1, message = "pageSize 必须大于等于 1")
    @Max(value = 100, message = "pageSize 必须小于等于 100")
    private Long pageSize = 10L;

    // 角色名称/编码 模糊查询
    private String keyword;

    private Integer status;
}
