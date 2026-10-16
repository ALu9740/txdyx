package com.txdyx.dict.convert;

import com.txdyx.dict.entity.Station;
import com.txdyx.dict.vo.StationOptionVO;
import com.txdyx.dict.vo.StationVO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 驿站转换接口
 *
 * @author Alu
 * @date 2026-10-16
 */
@Mapper
public interface StationConvert {
    StationConvert INSTANCE = Mappers.getMapper(StationConvert.class);

    List<StationVO> toStationVOList(List<Station> stations);

    List<StationOptionVO> toOptionVOList(List<Station> stations);
}