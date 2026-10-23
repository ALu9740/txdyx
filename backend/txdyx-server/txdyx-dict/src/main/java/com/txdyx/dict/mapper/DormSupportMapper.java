package com.txdyx.dict.mapper;

import com.txdyx.dict.vo.DormChainVO;
import com.txdyx.dict.vo.DormOptionVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 宿舍支持 Mapper 接口
 *
 * @author Alu
 * @date 2026-10-16
 */
public interface DormSupportMapper {

    /**
     * 查询宿舍区列表
     *
     * @return 宿舍区列表
     */
    List<DormOptionVO> selectAreas();

    /**
     * 查询宿舍区楼栋列表
     *
     * @param areaId 宿舍区ID
     * @return 宿舍区楼栋列表
     */
    List<DormOptionVO> selectBuildings(@Param("areaId") Long areaId);

    /**
     * 查询宿舍区楼栋楼层列表
     *
     * @param buildingId 宿舍区楼栋ID
     * @return 宿舍区楼栋楼层列表
     */
    List<DormOptionVO> selectFloors(@Param("buildingId") Long buildingId);

    /**
     * 查询宿舍区楼栋楼层列表
     *
     * @param floorId 宿舍区楼栋楼层ID
     * @return 宿舍区楼栋房间列表
     */
    List<DormOptionVO> selectRooms(@Param("floorId") Long floorId);

    /**
     * 查询宿舍完整路径，如：八区 九栋 1层 101
     *
     * @param roomId 宿舍区楼栋房间ID
     * @return 宿舍完整路径
     */
    String selectDormPath(@Param("roomId") Long roomId);

    /**
     * 统计绑定该房间的用户数（删除保护，跨表查 user）
     *
     * @param roomId 宿舍区楼栋房间ID
     * @return 绑定用户数
     */
    Long countRoomUserRef(@Param("roomId") Long roomId);

    /**
     * 按房间ID反查宿舍层级链（区→楼栋→楼层→房间）
     *
     * @param roomId 房间ID
     * @return 层级链节点列表
     */
    List<DormChainVO> selectDormChain(@Param("roomId") Long roomId);
}