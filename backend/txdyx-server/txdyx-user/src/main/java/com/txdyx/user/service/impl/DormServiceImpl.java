package com.txdyx.user.service.impl;

import com.txdyx.user.mapper.DormSupportMapper;
import com.txdyx.user.service.DormService;
import com.txdyx.user.vo.DormOptionVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 宿舍 服务实现
 *
 * @author Alu
 * @date 2026-10-13
 */
@Service
@RequiredArgsConstructor
public class DormServiceImpl implements DormService {

    private final DormSupportMapper dormSupportMapper;

    @Override
    public List<DormOptionVO> areas() {
        return dormSupportMapper.selectAreas();
    }

    @Override
    public List<DormOptionVO> buildings(Long areaId) {
        return dormSupportMapper.selectBuildings(areaId);
    }

    @Override
    public List<DormOptionVO> floors(Long buildingId) {
        return dormSupportMapper.selectFloors(buildingId);
    }

    @Override
    public List<DormOptionVO> rooms(Long floorId) {
        return dormSupportMapper.selectRooms(floorId);
    }
}