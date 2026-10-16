package com.txdyx.user.controller;

import com.txdyx.common.core.Result;
import com.txdyx.user.service.DormService;
import com.txdyx.user.vo.DormOptionVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 宿舍 控制器
 *
 * @author Alu
 * @date 2026-10-13
 */
@RestController
@RequestMapping("/api/dorm")
@RequiredArgsConstructor
public class DormController {

    private final DormService dormService;

    /**
     * 获取宿舍区域选项列表
     */
    @GetMapping("/areas")
    public Result<List<DormOptionVO>> areas() {
        return Result.success(dormService.areas());
    }

    /**
     * 获取宿舍楼选项列表
     */
    @GetMapping("/buildings")
    public Result<List<DormOptionVO>> buildings(@RequestParam Long areaId) {
        return Result.success(dormService.buildings(areaId));
    }

    /**
     * 获取宿舍楼层选项列表
     */
    @GetMapping("/floors")
    public Result<List<DormOptionVO>> floors(@RequestParam Long buildingId) {
        return Result.success(dormService.floors(buildingId));
    }

    /**
     * 获取宿舍房间选项列表
     */
    @GetMapping("/rooms")
    public Result<List<DormOptionVO>> rooms(@RequestParam Long floorId) {
        return Result.success(dormService.rooms(floorId));
    }
}