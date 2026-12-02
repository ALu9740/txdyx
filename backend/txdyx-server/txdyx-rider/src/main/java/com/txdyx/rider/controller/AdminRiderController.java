package com.txdyx.rider.controller;

import com.txdyx.common.annotation.OperLog;
import com.txdyx.common.core.PageResult;
import com.txdyx.common.core.Result;
import com.txdyx.common.enums.OperType;
import com.txdyx.rider.dto.RiderPageDTO;
import com.txdyx.rider.dto.RiderRejectDTO;
import com.txdyx.rider.dto.RiderStatusDTO;
import com.txdyx.rider.service.RiderService;
import com.txdyx.rider.vo.AdminRiderVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 骑手管理 控制器
 *
 * @author Alu
 * @date 2026-10-16
 */
@RestController
@RequestMapping("/api/admin/rider")
@RequiredArgsConstructor
public class AdminRiderController {

    private final RiderService riderService;

    /**
     * 骑手分页查询
     *
     * @param riderPageDTO 查询条件
     * @return 分页结果
     */
    @GetMapping("/page")
    public Result<PageResult<AdminRiderVO>> page(@Valid RiderPageDTO riderPageDTO) {
        return Result.success(riderService.adminPage(riderPageDTO));
    }

    /**
     * 审核通过
     *
     * @param id 骑手记录ID
     * @return 审核结果
     */
    @OperLog(module = "骑手管理", type = OperType.AUDIT, desc = "审核通过骑手申请")
    @PostMapping("/{id}/approve")
    public Result<Void> approve(@PathVariable Long id) {
        riderService.approve(id);
        return Result.success();
    }

    /**
     * 审核驳回
     *
     * @param id              骑手记录ID
     * @param riderRejectDTO  驳回原因
     * @return 审核结果
     */
    @OperLog(module = "骑手管理", type = OperType.AUDIT, desc = "审核驳回骑手申请")
    @PostMapping("/{id}/reject")
    public Result<Void> reject(@PathVariable Long id, @Valid @RequestBody RiderRejectDTO riderRejectDTO) {
        riderService.reject(id, riderRejectDTO.getRemark());
        return Result.success();
    }

    /**
     * 禁用/启用骑手
     *
     * @param id             骑手记录ID
     * @param riderStatusDTO 目标状态
     * @return 操作结果
     */
    @OperLog(module = "骑手管理", type = OperType.STATUS, desc = "禁用/启用骑手")
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @Valid @RequestBody RiderStatusDTO riderStatusDTO) {
        riderService.updateStatus(id, riderStatusDTO);
        return Result.success();
    }
}