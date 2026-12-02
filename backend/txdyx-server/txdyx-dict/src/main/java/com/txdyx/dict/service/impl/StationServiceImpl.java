package com.txdyx.dict.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.txdyx.common.constant.CacheConstants;
import com.txdyx.common.core.PageResult;
import com.txdyx.common.exception.BusinessException;
import com.txdyx.common.util.CacheService;
import com.txdyx.dict.convert.StationConvert;
import com.txdyx.dict.dto.StationPageDTO;
import com.txdyx.dict.dto.StationSaveDTO;
import com.txdyx.dict.entity.Station;
import com.txdyx.dict.enums.DictErrorCode;
import com.txdyx.dict.mapper.StationMapper;
import com.txdyx.dict.mapper.StationSupportMapper;
import com.txdyx.dict.service.StationService;
import com.txdyx.dict.vo.StationOptionVO;
import com.txdyx.dict.vo.StationVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 驿站 服务实现
 *
 * @author Alu
 * @date 2026-10-16
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StationServiceImpl implements StationService {

    private final StationMapper stationMapper;
    private final StationSupportMapper stationSupportMapper;
    private final CacheService cacheService;

    @Override
    public List <StationOptionVO> options () {
        return cacheService.getOrLoad(CacheConstants.STATION_OPTIONS, CacheConstants.DICT_TTL, () -> {
            // 查询启用的驿站列表 按 sort_order 升序、id 升序
            List <Station> stations = stationMapper.selectList(Wrappers.<Station>lambdaQuery()
                .eq(Station::getStatus, 0 )
                .orderByAsc(Station::getSortOrder)
                .orderByAsc(Station::getId));
            return new ArrayList<>(StationConvert.INSTANCE.toOptionVOList(stations));
        });
    }

    @Override
    public PageResult<StationVO> page(StationPageDTO stationPageDTO) {
        // 初始化分页参数
        Page<Station> page = new Page<>(stationPageDTO.getPageNum(), stationPageDTO.getPageSize());
        // 构建查询条件
        LambdaQueryWrapper<Station> wrapper = new LambdaQueryWrapper<Station>()
                .and(StrUtil.isNotBlank(stationPageDTO.getKeyword()), w -> w
                        .like(Station::getName, stationPageDTO.getKeyword())
                        .or()
                        .like(Station::getAddress, stationPageDTO.getKeyword()))
                .eq(stationPageDTO.getStatus() != null, Station::getStatus, stationPageDTO.getStatus())
                .orderByAsc(Station::getSortOrder)
                .orderByAsc(Station::getId);
        // 执行分页查询
        IPage<Station> result = stationMapper.selectPage(page, wrapper);
        // 转换为VO列表
        List<StationVO> records = StationConvert.INSTANCE.toStationVOList(result.getRecords());
        // 返回分页结果
        return PageResult.of(result.getTotal(), result.getCurrent(), result.getSize(), records);
    }

    @Override
    public void create(StationSaveDTO stationSaveDTO) {
        // 校验名称是否唯一
        checkNameUnique(stationSaveDTO.getName(), null);
        Station station = new Station();
        applySave(station, stationSaveDTO);
        station.setStatus(0);
        stationMapper.insert(station);
        // 删除缓存
        cacheService.evict(CacheConstants.STATION_OPTIONS);
    }

    @Override
    public void update(Long id, StationSaveDTO stationSaveDTO) {
        // 校验驿站是否存在
        Station station = stationMapper.selectById(id);
        if (station == null) {
            throw new BusinessException(DictErrorCode.STATION_NOT_FOUND);
        }
        // 校验名称是否唯一
        checkNameUnique(stationSaveDTO.getName(), id);
        // 应用更新字段
        applySave(station, stationSaveDTO);
        stationMapper.updateById(station);
        // 删除缓存
        cacheService.evict(CacheConstants.STATION_OPTIONS);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        // 校验驿站是否存在
        Station station = stationMapper.selectById(id);
        if (station == null) {
            throw new BusinessException(DictErrorCode.STATION_NOT_FOUND);
        }
        // 应用更新字段
        stationMapper.update(null, Wrappers.<Station>lambdaUpdate()
                .set(Station::getStatus, status)
                .eq(Station::getId, id));
        // 删除缓存
        cacheService.evict(CacheConstants.STATION_OPTIONS);
    }

    @Override
    public void delete(Long id) {
        // 校验驿站是否存在
        Station station = stationMapper.selectById(id);
        if (station == null) {
            throw new BusinessException(DictErrorCode.STATION_NOT_FOUND);
        }
        // 校验驿站是否有订单引用
        Long refCount = stationSupportMapper.countStationOrderRef(id);
        if (refCount != null && refCount > 0) {
            throw new BusinessException(DictErrorCode.STATION_HAS_ORDERS);
        }
        // 删除驿站
        stationMapper.deleteById(id);

        // 删除缓存
        cacheService.evict(CacheConstants.STATION_OPTIONS);
    }

    /**
     * 名称全局唯一（编辑时排除自身）
     */
    private void checkNameUnique(String name, Long excludeId) {
        // 校验名称是否唯一
        Long count = stationMapper.selectCount(Wrappers.<Station>lambdaQuery()
                .eq(Station::getName, name)
                .ne(excludeId != null, Station::getId, excludeId));
        if (count != null && count > 0) {
            throw new BusinessException(DictErrorCode.STATION_NAME_EXISTS);
        }
    }

    /**
     * 应用更新字段
     */
    private void applySave(Station station, StationSaveDTO stationSaveDTO) {
        station.setName(stationSaveDTO.getName());
        station.setType(stationSaveDTO.getType());
        station.setAddress(stationSaveDTO.getAddress());
        station.setSortOrder(stationSaveDTO.getSortOrder());
    }

}