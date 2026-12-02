package com.txdyx.dict.controller;

import com.txdyx.common.annotation.OperLog;
import com.txdyx.common.core.PageResult;
import com.txdyx.common.core.Result;
import com.txdyx.common.enums.OperType;
import com.txdyx.dict.dto.StationPageDTO;
import com.txdyx.dict.dto.StationSaveDTO;
import com.txdyx.dict.service.StationService;
import com.txdyx.dict.vo.StationVO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 驿站管理 控制器
 *
 * @author Alu
 * @date 2026-10-16
 */
@RestController
@RequestMapping("/api/admin/station")
@RequiredArgsConstructor
public class AdminStationController {

    private final StationService stationService;

    /**
     * 驿站分页
     */
    @GetMapping("/page")
    public Result<PageResult<StationVO>> page(@Valid StationPageDTO stationPageDTO) {
        return Result.success(stationService.page(stationPageDTO));
    }

    /**
     * 新增驿站
     */
    @OperLog(module = "驿站管理", type = OperType.CREATE, desc = "新增驿站")
    @PostMapping
    public Result<Void> create(@Valid @RequestBody StationSaveDTO stationSaveDTO) {
        stationService.create(stationSaveDTO);
        return Result.success();
    }

    /**
     * 编辑驿站
     */
    @OperLog(module = "驿站管理", type = OperType.UPDATE, desc = "编辑驿站")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody StationSaveDTO stationSaveDTO) {
        stationService.update(id, stationSaveDTO);
        return Result.success();
    }

    /**
     * 启用/停用
     */
    @OperLog(module = "驿站管理", type = OperType.STATUS, desc = "启用/停用驿站")
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @Valid @NotNull(message = "status 不能为空") @Min(0) @Max(1) Integer status) {
        stationService.updateStatus(id, status);
        return Result.success();
    }

    /**
     * 删除驿站
     */
    @OperLog(module = "驿站管理", type = OperType.DELETE, desc = "删除驿站")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        stationService.delete(id);
        return Result.success();
    }
}