package com.txdyx.dict.service;

import com.txdyx.common.core.PageResult;
import com.txdyx.dict.dto.StationPageDTO;
import com.txdyx.dict.dto.StationSaveDTO;
import com.txdyx.dict.vo.StationOptionVO;
import com.txdyx.dict.vo.StationVO;

import java.util.List;

/**
 * 驿站 服务接口
 *
 * @author Alu
 * @date 2026-10-16
 */
public interface StationService {

    /**
     * 查询启用的驿站列表
     *
     * @return 按 sort_order 升序、id 升序
     */
    List<StationOptionVO> options();

    /**
     * 管理端驿站分页
     *
     * @param stationPageDTO 分页与筛选条件
     * @return 驿站分页
     */
    PageResult<StationVO> page(StationPageDTO stationPageDTO);

    /**
     * 新增驿站
     *
     * @param stationSaveDTO 新增驿站信息
     */
    void create(StationSaveDTO stationSaveDTO);

    /**
     * 编辑驿站
     *
     * @param id 驿站ID
     * @param stationSaveDTO 编辑驿站信息
     */
    void update(Long id, StationSaveDTO stationSaveDTO);

    /**
     * 启用/停用
     *
     * @param id 驿站ID
     * @param status 0正常 1停用
     */
    void updateStatus(Long id, Integer status);

    /**
     * 删除
     *
     * @param id 驿站ID
     */
    void delete(Long id);
}