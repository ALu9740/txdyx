package com.txdyx.wallet.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.txdyx.wallet.dto.AdminTransactionPageDTO;
import com.txdyx.wallet.vo.AdminTransactionVO;
import org.apache.ibatis.annotations.Param;

/**
 * 钱包支持 Mapper 接口（跨表联查）
 *
 * @author Alu
 * @date 2026-10-16
 */
public interface WalletSupportMapper {

    /**
     * 管理端流水分页联表查询
     *
     * @param page                    MP 分页参数
     * @param adminTransactionPageDTO 查询条件
     * @return 管理端流水分页
     */
    IPage<AdminTransactionVO> selectTransactionPage(Page<AdminTransactionVO> page, @Param("q") AdminTransactionPageDTO adminTransactionPageDTO);
}