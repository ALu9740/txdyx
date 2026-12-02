package com.txdyx.system.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 系统操作日志 分页查询 DTO
 *
 * @author Alu
 * @date 2026-12-02
 */
@Data
public class SysOperLogPageDTO {

    @NotNull(message = "pageNum 不能为空")
    @Min(value = 1, message = "pageNum 必须大于等于 1")
    private Long pageNum = 1L;

    @NotNull(message = "pageSize 不能为空")
    @Min(value = 1, message = "pageSize 必须大于等于 1")
    @Max(value = 100, message = "pageSize 必须小于等于 100")
    private Long pageSize = 10L;

    /**
     * 操作人账号（学号）模糊查询
     */
    private String operUsername;

    /**
     * 操作模块模糊查询
     */
    private String module;

    /**
     * 操作类型：0其他 1新增 2修改 3删除 4审核 5状态流转 6权限分配 7导出
     */
    private Integer type;

    /**
     * 执行结果：1成功 0失败
     */
    private Integer status;

    /**
     * 操作IP模糊查询
     */
    private String ip;

    /**
     * 操作时间起
     */
    private LocalDateTime beginTime;

    /**
     * 操作时间止
     */
    private LocalDateTime endTime;
}
