package com.txdyx.wallet.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.txdyx.wallet.entity.Wallet;
import org.apache.ibatis.annotations.Param;

/**
 * 钱包 Mapper 接口
 *
 * @author Alu
 * @date 2026-10-16
 */
public interface WalletMapper extends BaseMapper<Wallet> {

    /**
     * 按用户ID锁定读取钱包（FOR UPDATE 行锁）
     *
     * @param userId 用户ID
     * @return 钱包记录（无则 null）
     */
    Wallet selectByUserIdForUpdate(@Param("userId") Long userId);
}