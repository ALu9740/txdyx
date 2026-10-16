package com.txdyx.wallet.convert;

import com.txdyx.wallet.entity.Wallet;
import com.txdyx.wallet.entity.WalletTransaction;
import com.txdyx.wallet.vo.TransactionVO;
import com.txdyx.wallet.vo.WalletVO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 钱包转换接口
 *
 * @author Alu
 * @date 2026-10-16
 */
@Mapper
public interface WalletConvert {
    WalletConvert INSTANCE = Mappers.getMapper(WalletConvert.class);

    WalletVO toWalletVO(Wallet wallet);

    List<TransactionVO> toTransactionVOList(List<WalletTransaction> transactions);
}