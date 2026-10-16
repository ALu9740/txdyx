package com.txdyx.dict.controller;

import com.txdyx.common.core.Result;
import com.txdyx.dict.service.StationService;
import com.txdyx.dict.vo.StationOptionVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 驿站 控制器
 *
 * @author Alu
 * @date 2026-10-16
 */
@RestController
@RequestMapping("/api/station")
@RequiredArgsConstructor
public class StationController {

    private final StationService stationService;

    /**
     * 启用的驿站列表
     */
    @GetMapping("/list")
    public Result<List<StationOptionVO>> list() {
        return Result.success(stationService.options());
    }
}