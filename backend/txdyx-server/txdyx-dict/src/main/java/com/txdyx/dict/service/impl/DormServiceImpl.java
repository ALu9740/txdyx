package com.txdyx.dict.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.txdyx.common.constant.CacheConstants;
import com.txdyx.common.exception.BusinessException;
import com.txdyx.common.util.CacheService;
import com.txdyx.dict.dto.DormAreaDTO;
import com.txdyx.dict.dto.DormBuildingDTO;
import com.txdyx.dict.dto.DormFloorDTO;
import com.txdyx.dict.dto.DormRoomDTO;
import com.txdyx.dict.entity.DormArea;
import com.txdyx.dict.entity.DormBuilding;
import com.txdyx.dict.entity.DormFloor;
import com.txdyx.dict.entity.DormRoom;
import com.txdyx.dict.enums.DictErrorCode;
import com.txdyx.dict.mapper.DormAreaMapper;
import com.txdyx.dict.mapper.DormBuildingMapper;
import com.txdyx.dict.mapper.DormFloorMapper;
import com.txdyx.dict.mapper.DormRoomMapper;
import com.txdyx.dict.mapper.DormSupportMapper;
import com.txdyx.dict.service.DormService;
import com.txdyx.dict.vo.DormChainVO;
import com.txdyx.dict.vo.DormOptionVO;
import com.txdyx.dict.vo.DormTreeVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 宿舍 服务实现
 *
 * @author Alu
 * @date 2026-10-16
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DormServiceImpl implements DormService {

    private final DormAreaMapper dormAreaMapper;
    private final DormBuildingMapper dormBuildingMapper;
    private final DormFloorMapper dormFloorMapper;
    private final DormRoomMapper dormRoomMapper;
    private final DormSupportMapper dormSupportMapper;
    private final CacheService cacheService;


    @Override
    public List<DormOptionVO> areas() {
        String key = cacheService.versionedKey(CacheConstants.DORM_VER, CacheConstants.PREFIX + "dorm:areas");
        return cacheService.getOrLoad(key, CacheConstants.DICT_TTL,
                () -> new ArrayList<>(dormSupportMapper.selectAreas()));
    }

    @Override
    public List<DormOptionVO> buildings(Long areaId) {
        String key = cacheService.versionedKey(CacheConstants.DORM_VER, CacheConstants.PREFIX + "dorm:buildings:" + areaId);
        return cacheService.getOrLoad(key, CacheConstants.DICT_TTL,
                () -> new ArrayList<>(dormSupportMapper.selectBuildings(areaId)));
    }

    @Override
    public List<DormOptionVO> floors(Long buildingId) {
        String key = cacheService.versionedKey(CacheConstants.DORM_VER, CacheConstants.PREFIX + "dorm:floors:" + buildingId);
        return cacheService.getOrLoad(key, CacheConstants.DICT_TTL,
                () -> new ArrayList<>(dormSupportMapper.selectFloors(buildingId)));
    }

    @Override
    public List<DormOptionVO> rooms(Long floorId) {
        String key = cacheService.versionedKey(CacheConstants.DORM_VER, CacheConstants.PREFIX + "dorm:rooms:" + floorId);
        return cacheService.getOrLoad(key, CacheConstants.DICT_TTL,
                () -> new ArrayList<>(dormSupportMapper.selectRooms(floorId)));
    }

    @Override
    public String getRoomPath(Long roomId) {
        String key = cacheService.versionedKey(CacheConstants.DORM_VER, CacheConstants.PREFIX + "dorm:path:" + roomId);
        return cacheService.getOrLoad(key, CacheConstants.DICT_TTL,
                () -> dormSupportMapper.selectDormPath(roomId));
    }

    @Override
    public List<DormChainVO> getRoomChain(Long roomId) {
        String key = cacheService.versionedKey(CacheConstants.DORM_VER, CacheConstants.PREFIX + "dorm:chain:" + roomId);
        return cacheService.getOrLoad(key, CacheConstants.DICT_TTL,
                () -> new ArrayList<>(dormSupportMapper.selectDormChain(roomId)));
    }

    @Override
    public List<DormTreeVO> tree() {
        String key = cacheService.versionedKey(CacheConstants.DORM_VER, CacheConstants.PREFIX + "dorm:tree");
        // 缓存值必须可变集合：new ArrayList 包装 buildTree 的返回值
        return cacheService.getOrLoad(key, CacheConstants.DICT_TTL,
                () -> new ArrayList<>(buildTree()));
    }

    private List<DormTreeVO> buildTree() {
        // 查询所有宿舍
        List<DormArea> areas = dormAreaMapper.selectList(Wrappers.emptyWrapper());
        // 查询所有楼栋
        List<DormBuilding> buildings = dormBuildingMapper.selectList(Wrappers.emptyWrapper());
        // 查询所有楼层
        List<DormFloor> floors = dormFloorMapper.selectList(Wrappers.emptyWrapper());
        // 查询所有房间
        List<DormRoom> rooms = dormRoomMapper.selectList(Wrappers.emptyWrapper());

        // 按楼层分组
        Map<Long, List<DormTreeVO>> roomsByFloor = rooms.stream()
                .sorted(Comparator.comparing(DormRoom::getRoomNum))
                .map(r -> node(r.getId(), r.getRoomNum(), DormTreeVO.LEVEL_ROOM))
                .collect(Collectors.groupingBy(n -> rooms.stream()
                        .filter(r -> r.getId().equals(n.getId())).findFirst().orElseThrow().getFloorId()));

        // 按楼栋分组
        Map<Long, List<DormTreeVO>> floorsByBuilding = floors.stream()
                .sorted(Comparator.comparingInt(DormFloor::getFloorNum))
                .map(f -> {
                    DormTreeVO n = node(f.getId(), f.getFloorNum() + "层", DormTreeVO.LEVEL_FLOOR);
                    n.getChildren().addAll(roomsByFloor.getOrDefault(f.getId(), List.of()));
                    return n;
                })
                .collect(Collectors.groupingBy(n -> floors.stream()
                        .filter(f -> f.getId().equals(n.getId())).findFirst().orElseThrow().getBuildingId()));

        // 按宿舍分组
        Map<Long, List<DormTreeVO>> buildingsByArea = buildings.stream()
                .sorted(Comparator.comparing(DormBuilding::getName))
                .map(b -> {
                    DormTreeVO n = node(b.getId(), b.getName(), DormTreeVO.LEVEL_BUILDING);
                    n.getChildren().addAll(floorsByBuilding.getOrDefault(b.getId(), List.of()));
                    return n;
                })
                .collect(Collectors.groupingBy(n -> buildings.stream()
                        .filter(b -> b.getId().equals(n.getId())).findFirst().orElseThrow().getAreaId()));

        return areas.stream()
                .sorted(Comparator.comparing(DormArea::getName))
                .map(a -> {
                    DormTreeVO n = node(a.getId(), a.getName(), DormTreeVO.LEVEL_AREA);
                    n.getChildren().addAll(buildingsByArea.getOrDefault(a.getId(), List.of()));
                    return n;
                })
                .toList();
    }


    @Override
    public void createArea(DormAreaDTO dto) {
        // 检查宿舍区名称是否唯一
        checkAreaName(dto.getName(), null);
        // 新增宿舍区
        DormArea area = new DormArea();
        area.setName(dto.getName());
        dormAreaMapper.insert(area);
        // 写操作后调用，旧版本数据 key 全部失效
        cacheService.bumpVersion(CacheConstants.DORM_VER);
    }

    @Override
    public void updateArea(Long id, DormAreaDTO dto) {
        // 检查宿舍区是否存在
        if (dormAreaMapper.selectById(id) == null) {
            throw new BusinessException(DictErrorCode.AREA_NOT_FOUND);
        }
        // 检查宿舍区名称是否唯一
        checkAreaName(dto.getName(), id);
        // 更新宿舍区
        dormAreaMapper.update(null, Wrappers.<DormArea>lambdaUpdate()
                .set(DormArea::getName, dto.getName())
                .eq(DormArea::getId, id));
        // 写操作后调用，旧版本数据 key 全部失效
        cacheService.bumpVersion(CacheConstants.DORM_VER);
    }

    @Override
    public void deleteArea(Long id) {
        // 检查宿舍区是否存在
        if (dormAreaMapper.selectById(id) == null) {
            throw new BusinessException(DictErrorCode.AREA_NOT_FOUND);
        }
        // 检查宿舍区下是否有楼栋
        Long count = dormBuildingMapper.selectCount(Wrappers.<DormBuilding>lambdaQuery()
                .eq(DormBuilding::getAreaId, id));
        if (count != null && count > 0) {
            throw new BusinessException(DictErrorCode.AREA_HAS_BUILDINGS);
        }
        // 删除宿舍区
        dormAreaMapper.deleteById(id);
        // 写操作后调用，旧版本数据 key 全部失效
        cacheService.bumpVersion(CacheConstants.DORM_VER);
    }


    @Override
    public void createBuilding(DormBuildingDTO dto) {
        // 检查楼栋是否存在
        if (dormAreaMapper.selectById(dto.getAreaId()) == null) {
            throw new BusinessException(DictErrorCode.AREA_NOT_FOUND);
        }
        // 检查楼栋名称是否唯一
        checkBuildingName(dto.getAreaId(), dto.getName(), null);
        // 新增楼栋
        DormBuilding building = new DormBuilding();
        building.setAreaId(dto.getAreaId());
        building.setName(dto.getName());
        dormBuildingMapper.insert(building);
        // 写操作后调用，旧版本数据 key 全部失效
        cacheService.bumpVersion(CacheConstants.DORM_VER);
    }

    @Override
    public void updateBuilding(Long id, DormBuildingDTO dto) {
        // 检查楼栋是否存在
        DormBuilding building = dormBuildingMapper.selectById(id);
        if (building == null) {
            throw new BusinessException(DictErrorCode.BUILDING_NOT_FOUND);
        }
        // 检查楼栋是否存在
        if (dormAreaMapper.selectById(dto.getAreaId()) == null) {
            throw new BusinessException(DictErrorCode.AREA_NOT_FOUND);
        }
        // 检查楼栋名称是否唯一
        checkBuildingName(dto.getAreaId(), dto.getName(), id);
        // 更新楼栋
        dormBuildingMapper.update(null, Wrappers.<DormBuilding>lambdaUpdate()
                .set(DormBuilding::getAreaId, dto.getAreaId())
                .set(DormBuilding::getName, dto.getName())
                .eq(DormBuilding::getId, id));
        // 写操作后调用，旧版本数据 key 全部失效
        cacheService.bumpVersion(CacheConstants.DORM_VER);
    }

    @Override
    public void deleteBuilding(Long id) {
        // 检查楼栋是否存在
        if (dormBuildingMapper.selectById(id) == null) {
            throw new BusinessException(DictErrorCode.BUILDING_NOT_FOUND);
        }
        // 检查楼栋下是否有楼层
        Long count = dormFloorMapper.selectCount(Wrappers.<DormFloor>lambdaQuery()
                .eq(DormFloor::getBuildingId, id));
        if (count != null && count > 0) {
            throw new BusinessException(DictErrorCode.BUILDING_HAS_FLOORS);
        }
        // 删除楼栋
        dormBuildingMapper.deleteById(id);
        // 写操作后调用，旧版本数据 key 全部失效
        cacheService.bumpVersion(CacheConstants.DORM_VER);
    }


    @Override
    public void createFloor(DormFloorDTO dto) {
        // 检查楼栋是否存在
        if (dormBuildingMapper.selectById(dto.getBuildingId()) == null) {
            throw new BusinessException(DictErrorCode.BUILDING_NOT_FOUND);
        }
        // 检查楼层号是否唯一
        checkFloorNum(dto.getBuildingId(), dto.getFloorNum(), null);
        // 新增楼层
        DormFloor floor = new DormFloor();
        floor.setBuildingId(dto.getBuildingId());
        floor.setFloorNum(dto.getFloorNum());
        dormFloorMapper.insert(floor);
        // 写操作后调用，旧版本数据 key 全部失效
        cacheService.bumpVersion(CacheConstants.DORM_VER);
    }

    @Override
    public void updateFloor(Long id, DormFloorDTO dto) {
        // 检查楼层是否存在
        if (dormFloorMapper.selectById(id) == null) {
            throw new BusinessException(DictErrorCode.FLOOR_NOT_FOUND);
        }
        // 检查楼栋是否存在
        if (dormBuildingMapper.selectById(dto.getBuildingId()) == null) {
            throw new BusinessException(DictErrorCode.BUILDING_NOT_FOUND);
        }
        // 检查楼层号是否唯一
        checkFloorNum(dto.getBuildingId(), dto.getFloorNum(), id);
        // 更新楼层
        dormFloorMapper.update(null, Wrappers.<DormFloor>lambdaUpdate()
                .set(DormFloor::getBuildingId, dto.getBuildingId())
                .set(DormFloor::getFloorNum, dto.getFloorNum())
                .eq(DormFloor::getId, id));
        // 写操作后调用，旧版本数据 key 全部失效
        cacheService.bumpVersion(CacheConstants.DORM_VER);
    }

    @Override
    public void deleteFloor(Long id) {
        // 检查楼层是否存在
        if (dormFloorMapper.selectById(id) == null) {
            throw new BusinessException(DictErrorCode.FLOOR_NOT_FOUND);
        }
        // 检查楼层下是否有房间
        Long count = dormRoomMapper.selectCount(Wrappers.<DormRoom>lambdaQuery()
                .eq(DormRoom::getFloorId, id));
        if (count != null && count > 0) {
            throw new BusinessException(DictErrorCode.FLOOR_HAS_ROOMS);
        }
        // 删除楼层
        dormFloorMapper.deleteById(id);
        // 写操作后调用，旧版本数据 key 全部失效
        cacheService.bumpVersion(CacheConstants.DORM_VER);
    }


    @Override
    public void createRoom(DormRoomDTO dto) {
        // 检查楼层是否存在
        if (dormFloorMapper.selectById(dto.getFloorId()) == null) {
            throw new BusinessException(DictErrorCode.FLOOR_NOT_FOUND);
        }
        // 检查宿舍号是否唯一
        checkRoomNum(dto.getFloorId(), dto.getRoomNum(), null);
        // 新增宿舍
        DormRoom room = new DormRoom();
        room.setFloorId(dto.getFloorId());
        room.setRoomNum(dto.getRoomNum());
        dormRoomMapper.insert(room);
        // 写操作后调用，旧版本数据 key 全部失效
        cacheService.bumpVersion(CacheConstants.DORM_VER);
    }

    @Override
    public void updateRoom(Long id, DormRoomDTO dto) {
        // 检查宿舍是否存在
        if (dormRoomMapper.selectById(id) == null) {
            throw new BusinessException(DictErrorCode.ROOM_NOT_FOUND);
        }
        // 检查楼层是否存在
        if (dormFloorMapper.selectById(dto.getFloorId()) == null) {
            throw new BusinessException(DictErrorCode.FLOOR_NOT_FOUND);
        }
        // 检查宿舍号是否唯一
        checkRoomNum(dto.getFloorId(), dto.getRoomNum(), id);
        // 更新宿舍
        dormRoomMapper.update(null, Wrappers.<DormRoom>lambdaUpdate()
                .set(DormRoom::getFloorId, dto.getFloorId())
                .set(DormRoom::getRoomNum, dto.getRoomNum())
                .eq(DormRoom::getId, id));
        // 写操作后调用，旧版本数据 key 全部失效
        cacheService.bumpVersion(CacheConstants.DORM_VER);
    }

    @Override
    public void deleteRoom(Long id) {
        // 检查宿舍是否存在
        if (dormRoomMapper.selectById(id) == null) {
            throw new BusinessException(DictErrorCode.ROOM_NOT_FOUND);
        }
        // 检查宿舍下是否有用户引用
        Long refCount = dormSupportMapper.countRoomUserRef(id);
        if (refCount != null && refCount > 0) {
            throw new BusinessException(DictErrorCode.ROOM_IN_USE);
        }
        // 删除宿舍
        dormRoomMapper.deleteById(id);
        // 写操作后调用，旧版本数据 key 全部失效
        cacheService.bumpVersion(CacheConstants.DORM_VER);
    }




    /**
     * 检查宿舍区名称是否唯一
     */
    private void checkAreaName(String name, Long excludeId) {
        Long count = dormAreaMapper.selectCount(Wrappers.<DormArea>lambdaQuery()
                .eq(DormArea::getName, name)
                .ne(excludeId != null, DormArea::getId, excludeId));
        if (count != null && count > 0) {
            throw new BusinessException(DictErrorCode.AREA_NAME_EXISTS);
        }
    }

    /**
     * 检查楼栋名称是否唯一
     */
    private void checkBuildingName(Long areaId, String name, Long excludeId) {
        Long count = dormBuildingMapper.selectCount(Wrappers.<DormBuilding>lambdaQuery()
                .eq(DormBuilding::getAreaId, areaId)
                .eq(DormBuilding::getName, name)
                .ne(excludeId != null, DormBuilding::getId, excludeId));
        if (count != null && count > 0) {
            throw new BusinessException(DictErrorCode.BUILDING_NAME_EXISTS);
        }
    }

    /**
     * 检查楼层号是否唯一
     */
    private void checkFloorNum(Long buildingId, Integer floorNum, Long excludeId) {
        Long count = dormFloorMapper.selectCount(Wrappers.<DormFloor>lambdaQuery()
                .eq(DormFloor::getBuildingId, buildingId)
                .eq(DormFloor::getFloorNum, floorNum)
                .ne(excludeId != null, DormFloor::getId, excludeId));
        if (count != null && count > 0) {
            throw new BusinessException(DictErrorCode.FLOOR_NUM_EXISTS);
        }
    }

    /**
     * 检查宿舍号是否唯一
     */
    private void checkRoomNum(Long floorId, String roomNum, Long excludeId) {
        Long count = dormRoomMapper.selectCount(Wrappers.<DormRoom>lambdaQuery()
                .eq(DormRoom::getFloorId, floorId)
                .eq(DormRoom::getRoomNum, roomNum)
                .ne(excludeId != null, DormRoom::getId, excludeId));
        if (count != null && count > 0) {
            throw new BusinessException(DictErrorCode.ROOM_NUM_EXISTS);
        }
    }

    /**
     * 构建树节点
     */
    private DormTreeVO node(Long id, String name, String level) {
        DormTreeVO vo = new DormTreeVO();
        vo.setId(id);
        vo.setName(name);
        vo.setLevel(level);
        return vo;
    }
}