package com.txdyx.user.mapper;

import com.txdyx.user.vo.DormOptionVO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 宿舍 级联查询 Mapper 接口
 *
 * @author Alu
 * @date 2026-10-13
 */
public interface DormSupportMapper {
    /**
     * 查询宿舍区域选项
     *
     * @return 宿舍区域选项列表
     */
    List<DormOptionVO> selectAreas();

    /**
     * 查询宿舍楼选项
     *
     * @param areaId 宿舍区域 ID
     * @return 宿舍楼选项列表
     */
    List<DormOptionVO> selectBuildings(@Param("areaId") Long areaId);

    /**
     * 查询宿舍楼层选项
     *
     * @param buildingId 宿舍楼 ID
     * @return 宿舍楼层选项列表
     */
    List<DormOptionVO> selectFloors(@Param("buildingId") Long buildingId);

    /**
     * 查询宿舍房间选项
     *
     * @param floorId 宿舍楼层 ID
     * @return 宿舍房间选项列表
     */
    List<DormOptionVO> selectRooms(@Param("floorId") Long floorId);

    /**
     * 查询宿舍路径
     *
     * @param roomId 宿舍房间 ID
     * @return 宿舍路径
     */
    String selectDormPath(@Param("roomId") Long roomId);
}
