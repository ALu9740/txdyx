package com.txdyx.dict.mapper;

import org.apache.ibatis.annotations.Param;

/**
 * 驿站支持 Mapper 接口
 *
 * @author Alu
 * @date 2026-10-16
 */
public interface StationSupportMapper {

    /**
     * 统计引用该驿站的订单数（删除保护，跨表查 orders）
     *
     * @param stationId 驿站ID
     * @return 订单数
     */
    Long countStationOrderRef(@Param("stationId") Long stationId);
}