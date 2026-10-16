package com.txdyx.rider.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.txdyx.rider.dto.RiderPageDTO;
import com.txdyx.rider.vo.AdminRiderVO;
import org.apache.ibatis.annotations.Param;

/**
 * 骑手支持 Mapper 接口
 *
 * @author Alu
 * @date 2026-10-16
 */
public interface RiderSupportMapper {

    /**
     * 骑手分页联表查询
     *
     * @param page           MP 分页参数
     * @param riderPageDTO   查询条件
     * @return 管理端列表分页
     */
    IPage<AdminRiderVO> selectRiderPage(Page<AdminRiderVO> page, @Param("q") RiderPageDTO riderPageDTO);
}