package com.txdyx.user.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 管理员头像审核分页 DTO
 *
 * @author Alu
 * @date 2026-12-02
 */
@Data
public class AdminAvatarAuditPageDTO {
    @NotNull(message = "pageNum 不能为空")
    @Min(value = 1, message = "pageNum 必须大于等于 1")
    private Long pageNum;

    @NotNull(message = "pageSize 不能为空")
    @Min(value = 1, message = "pageSize 必须大于等于 1")
    @Max(value = 100, message = "pageSize 必须小于等于 100")
    private Long pageSize;

    // 学号/昵称 模糊查询
    private String keyword;

    // 头像状态 0-正常 1-已封禁
    private Integer avatarStatus;
}
