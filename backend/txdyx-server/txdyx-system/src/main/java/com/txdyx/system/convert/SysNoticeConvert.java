package com.txdyx.system.convert;

import com.txdyx.system.dto.NoticeSaveDTO;
import com.txdyx.system.entity.SysNotice;
import com.txdyx.system.vo.AdminNoticeVO;
import com.txdyx.system.vo.NoticeDetailVO;
import com.txdyx.system.vo.NoticeVO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 平台公告 转换器
 *
 * @author Alu
 * @date 2026-11-17
 */
@Mapper
public interface SysNoticeConvert {
    SysNoticeConvert INSTANCE = Mappers.getMapper(SysNoticeConvert.class);
    NoticeVO toVO(SysNotice sysNotice);
    List<NoticeVO> toVOList(List<SysNotice> sysNoticeList);
    AdminNoticeVO toAdminVO(SysNotice sysNotice);
    List<AdminNoticeVO> toAdminVOList(List<SysNotice> sysNoticeList);
    NoticeDetailVO toDetailVO(SysNotice sysNotice);
    SysNotice toEntity(NoticeSaveDTO noticeSaveDTO);
}
