package com.txdyx.dict.controller;

import com.txdyx.common.annotation.OperLog;
import com.txdyx.common.core.Result;
import com.txdyx.common.enums.OperType;
import com.txdyx.dict.dto.DormAreaDTO;
import com.txdyx.dict.dto.DormBuildingDTO;
import com.txdyx.dict.dto.DormFloorDTO;
import com.txdyx.dict.dto.DormRoomDTO;
import com.txdyx.dict.service.DormService;
import com.txdyx.dict.vo.DormTreeVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 宿舍管理 控制器
 *
 * @author Alu
 * @date 2026-10-16
 */
@RestController
@RequestMapping("/api/admin/dorm")
@RequiredArgsConstructor
public class AdminDormController {

    private final DormService dormService;

    /**
     * 宿舍全树
     */
    @GetMapping("/tree")
    public Result<List<DormTreeVO>> tree() {
        return Result.success(dormService.tree());
    }


    /**
     * 新增宿舍区
     */
    @OperLog(module = "宿舍管理", type = OperType.CREATE, desc = "新增宿舍区")
    @PostMapping("/areas")
    public Result<Void> createArea(@Valid @RequestBody DormAreaDTO dormAreaDTO) {
        dormService.createArea(dormAreaDTO);
        return Result.success();
    }

    /**
     * 编辑宿舍区
     */
    @OperLog(module = "宿舍管理", type = OperType.UPDATE, desc = "编辑宿舍区")
    @PutMapping("/areas/{id}")
    public Result<Void> updateArea(@PathVariable Long id, @Valid @RequestBody DormAreaDTO dormAreaDTO) {
        dormService.updateArea(id, dormAreaDTO);
        return Result.success();
    }

    /**
     * 删除宿舍区
     */
    @OperLog(module = "宿舍管理", type = OperType.DELETE, desc = "删除宿舍区")
    @DeleteMapping("/areas/{id}")
    public Result<Void> deleteArea(@PathVariable Long id) {
        dormService.deleteArea(id);
        return Result.success();
    }


    /**
     * 新增楼栋
     */
    @OperLog(module = "宿舍管理", type = OperType.CREATE, desc = "新增楼栋")
    @PostMapping("/buildings")
    public Result<Void> createBuilding(@Valid @RequestBody DormBuildingDTO dormBuildingDTO) {
        dormService.createBuilding(dormBuildingDTO);
        return Result.success();
    }

    /**
     * 编辑楼栋
     */
    @OperLog(module = "宿舍管理", type = OperType.UPDATE, desc = "编辑楼栋")
    @PutMapping("/buildings/{id}")
    public Result<Void> updateBuilding(@PathVariable Long id, @Valid @RequestBody DormBuildingDTO dormBuildingDTO) {
        dormService.updateBuilding(id, dormBuildingDTO);
        return Result.success();
    }

    /**
     * 删除楼栋
     */
    @OperLog(module = "宿舍管理", type = OperType.DELETE, desc = "删除楼栋")
    @DeleteMapping("/buildings/{id}")
    public Result<Void> deleteBuilding(@PathVariable Long id) {
        dormService.deleteBuilding(id);
        return Result.success();
    }


    /**
     * 新增楼层
     */
    @OperLog(module = "宿舍管理", type = OperType.CREATE, desc = "新增楼层")
    @PostMapping("/floors")
    public Result<Void> createFloor(@Valid @RequestBody DormFloorDTO dormFloorDTO) {
        dormService.createFloor(dormFloorDTO);
        return Result.success();
    }

    /**
     * 编辑楼层
     */
    @OperLog(module = "宿舍管理", type = OperType.UPDATE, desc = "编辑楼层")
    @PutMapping("/floors/{id}")
    public Result<Void> updateFloor(@PathVariable Long id, @Valid @RequestBody DormFloorDTO dormFloorDTO) {
        dormService.updateFloor(id, dormFloorDTO);
        return Result.success();
    }

    /**
     * 删除楼层
     */
    @OperLog(module = "宿舍管理", type = OperType.DELETE, desc = "删除楼层")
    @DeleteMapping("/floors/{id}")
    public Result<Void> deleteFloor(@PathVariable Long id) {
        dormService.deleteFloor(id);
        return Result.success();
    }


    /**
     * 新增房间
     */
    @OperLog(module = "宿舍管理", type = OperType.CREATE, desc = "新增房间")
    @PostMapping("/rooms")
    public Result<Void> createRoom(@Valid @RequestBody DormRoomDTO dormRoomDTO) {
        dormService.createRoom(dormRoomDTO);
        return Result.success();
    }

    /**
     * 编辑房间
     */
    @OperLog(module = "宿舍管理", type = OperType.UPDATE, desc = "编辑房间")
    @PutMapping("/rooms/{id}")
    public Result<Void> updateRoom(@PathVariable Long id, @Valid @RequestBody DormRoomDTO dormRoomDTO) {
        dormService.updateRoom(id, dormRoomDTO);
        return Result.success();
    }

    /**
     * 删除房间
     */
    @OperLog(module = "宿舍管理", type = OperType.DELETE, desc = "删除房间")
    @DeleteMapping("/rooms/{id}")
    public Result<Void> deleteRoom(@PathVariable Long id) {
        dormService.deleteRoom(id);
        return Result.success();
    }
}