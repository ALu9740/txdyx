package com.txdyx.system.controller;

import com.txdyx.common.annotation.OperLog;
import com.txdyx.common.core.PageResult;
import com.txdyx.common.core.Result;
import com.txdyx.common.enums.OperType;
import com.txdyx.system.dto.SysOperLogPageDTO;
import com.txdyx.system.service.SysOperLogService;
import com.txdyx.system.vo.SysOperLogVO;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 系统操作日志 控制器
 *
 * @author Alu
 * @date 2026-12-02
 */
@RestController
@RequestMapping("/api/admin/sys/oper-log")
@RequiredArgsConstructor
public class SysOperLogController {

    private final SysOperLogService sysOperLogService;

    /**
     * 分页查询操作日志
     */
    @GetMapping("/page")
    public Result<PageResult<SysOperLogVO>> page(@Valid SysOperLogPageDTO sysOperLogPageDTO) {
        return Result.success(sysOperLogService.page(sysOperLogPageDTO));
    }

    /**
     * 导出操作日志 Excel（导出行为本身也留痕）
     */
    @OperLog(module = "操作日志", type = OperType.EXPORT, desc = "导出操作日志")
    @GetMapping("/export")
    public void export(@Valid SysOperLogPageDTO sysOperLogPageDTO, HttpServletResponse response) {
        sysOperLogService.export(sysOperLogPageDTO, response);
    }
}
