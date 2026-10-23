package com.txdyx.dict.service;

import com.txdyx.dict.dto.DormAreaDTO;
import com.txdyx.dict.dto.DormBuildingDTO;
import com.txdyx.dict.dto.DormFloorDTO;
import com.txdyx.dict.dto.DormRoomDTO;
import com.txdyx.dict.vo.DormChainVO;
import com.txdyx.dict.vo.DormOptionVO;
import com.txdyx.dict.vo.DormTreeVO;

import java.util.List;

/**
 * 宿舍 服务接口
 *
 * @author Alu
 * @date 2026-10-16
 */
public interface DormService {

    /**
     * 宿舍区选项列表
     *
     * @return 宿舍区列表
     */
    List<DormOptionVO> areas();

    /**
     * 楼栋选项列表
     *
     * @param areaId 宿舍区ID
     * @return 宿舍区楼栋列表
     */
    List<DormOptionVO> buildings(Long areaId);

    /**
     * 楼层选项列表
     *
     * @param buildingId 宿舍区楼栋ID
     * @return 宿舍区楼栋楼层列表
     */
    List<DormOptionVO> floors(Long buildingId);

    /**
     * 房间选项列表
     *
     * @param floorId 宿舍区楼栋楼层ID
     * @return 宿舍区楼栋房间列表
     */
    List<DormOptionVO> rooms(Long floorId);

    /**
     * 拼接宿舍完整路径
     *
     * @param roomId 宿舍区楼栋房间ID
     * @return 宿舍完整路径
     */
    String getRoomPath(Long roomId);

    /**
     * 管理端宿舍全树
     *
     * @return 宿舍区树
     */
    List<DormTreeVO> tree();

    /**
     * 新增宿舍区
     *
     * @param dormAreaDTO 新增宿舍区信息
     */
    void createArea(DormAreaDTO dormAreaDTO);

    /**
     * 编辑宿舍区
     *
     * @param id 宿舍区ID
     * @param dormAreaDTO 编辑宿舍区信息
     */
    void updateArea(Long id, DormAreaDTO dormAreaDTO);

    /**
     * 删除宿舍区
     *
     * @param id 宿舍区ID
     */
    void deleteArea(Long id);

    /**
     * 新增楼栋
     *
     * @param dormBuildingDTO 新增楼栋信息
     */
    void createBuilding(DormBuildingDTO dormBuildingDTO);

    /**
     * 编辑楼栋
     *
     * @param id 宿舍区楼栋ID
     * @param dormBuildingDTO 编辑楼栋信息
     */
    void updateBuilding(Long id, DormBuildingDTO dormBuildingDTO);

    /**
     * 删除楼栋
     *
     * @param id 宿舍区楼栋ID
     */
    void deleteBuilding(Long id);

    /**
     * 新增楼层
     *
     * @param dormFloorDTO 新增楼层信息
     */
    void createFloor(DormFloorDTO dormFloorDTO);

    /**
     * 编辑楼层
     *
     * @param id 宿舍区楼栋楼层ID
     * @param dormFloorDTO 编辑楼层信息
     */
    void updateFloor(Long id, DormFloorDTO dormFloorDTO);

    /**
     * 删除楼层
     *
     * @param id 宿舍区楼栋楼层ID
     */
    void deleteFloor(Long id);

    /**
     * 新增房间
     *
     * @param dormRoomDTO 新增房间信息
     */
    void createRoom(DormRoomDTO dormRoomDTO);

    /**
     * 编辑房间
     *
     * @param id 宿舍区楼栋房间ID
     * @param dormRoomDTO 编辑房间信息
     */
    void updateRoom(Long id, DormRoomDTO dormRoomDTO);

    /**
     * 删除房间
     *
     * @param id 宿舍区楼栋房间ID
     */
    void deleteRoom(Long id);

    /**
     * 按房间反查宿舍层级链（1区/2楼栋/3楼层/4房间）
     *
     * @param roomId 房间ID
     * @return 层级链节点列表
     */
    List<DormChainVO> getRoomChain(Long roomId);
}