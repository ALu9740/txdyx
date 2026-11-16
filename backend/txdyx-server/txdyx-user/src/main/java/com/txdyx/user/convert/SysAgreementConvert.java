package com.txdyx.user.convert;

import com.txdyx.user.entity.SysAgreement;
import com.txdyx.user.vo.AgreementVO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 服务协议转换接口
 *
 * @author Alu
 * @date 2026-11-16
 */
@Mapper
public interface SysAgreementConvert {
    SysAgreementConvert INSTANCE = Mappers.getMapper(SysAgreementConvert.class);

    AgreementVO toVO(SysAgreement sysAgreement);
    List<AgreementVO> toVOList(List<SysAgreement> sysAgreements);
}
