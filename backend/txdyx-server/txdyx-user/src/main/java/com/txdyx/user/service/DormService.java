package com.txdyx.user.service;

import com.txdyx.user.vo.DormOptionVO;

import java.util.List;

/**
 * 宿舍 服务接口
 *
 * @author Alu
 * @date 2026-10-13
 */
public interface DormService {

    /**
     * 查询所有宿舍区域选项
     *
     * @return 宿舍区域选项列表
     */
    List<DormOptionVO> areas();

    /**
     * 查询所有宿舍楼栋选项
     *
     * @param areaId 宿舍区域 ID
     * @return 宿舍楼栋选项列表
     */
    List<DormOptionVO> buildings(Long areaId);

    /**
     * 查询所有宿舍楼层选项
     *
     * @param buildingId 宿舍楼栋 ID
     * @return 宿舍楼层选项列表
     */
    List<DormOptionVO> floors(Long buildingId);

    /**
     * 查询所有宿舍房间选项
     *
     * @param floorId 宿舍楼层 ID
     * @return 宿舍房间选项列表
     */
    List<DormOptionVO> rooms(Long floorId);
}
