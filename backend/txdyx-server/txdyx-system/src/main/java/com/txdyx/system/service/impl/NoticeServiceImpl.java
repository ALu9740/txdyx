package com.txdyx.system.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.txdyx.common.constant.CacheConstants;
import com.txdyx.common.core.PageResult;
import com.txdyx.common.exception.BusinessException;
import com.txdyx.common.util.CacheService;
import com.txdyx.system.convert.SysNoticeConvert;
import com.txdyx.system.dto.AdminNoticePageDTO;
import com.txdyx.system.dto.NoticeSaveDTO;
import com.txdyx.system.entity.SysNotice;
import com.txdyx.system.enums.NoticeStatusEnum;
import com.txdyx.system.enums.NoticeTypeEnum;
import com.txdyx.system.enums.SystemErrorCode;
import com.txdyx.system.mapper.SysNoticeMapper;
import com.txdyx.system.service.NoticeService;
import com.txdyx.system.vo.AdminNoticeVO;
import com.txdyx.system.vo.NoticeDetailVO;
import com.txdyx.system.vo.NoticeVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 平台公告 服务实现
 *
 * @author Alu
 * @date 2026-11-17
 */
@Service
@RequiredArgsConstructor
public class NoticeServiceImpl extends ServiceImpl<SysNoticeMapper, SysNotice> implements NoticeService {

    private final CacheService cacheService;

    @Override
    public NoticeVO latest() {
        return cacheService.getOrLoad(CacheConstants.NOTICE_LATEST, CacheConstants.NOTICE_TTL, () -> {
            SysNotice sysNotice = lambdaQuery()
                    .eq(SysNotice::getStatus, NoticeStatusEnum.PUBLISHED.getCode())
                    .orderByDesc(SysNotice::getTop)
                    .orderByDesc(SysNotice::getPublishTime)
                    .last("LIMIT 1")
                    .one();
            return sysNotice == null ? null : SysNoticeConvert.INSTANCE.toVO(sysNotice);
        });
    }

    @Override
    public List<NoticeVO> page(Long pageNum, Long pageSize, Integer type) {
        if (type != null && !NoticeTypeEnum.isValid(type)) {
            throw new BusinessException(SystemErrorCode.NOTICE_TYPE_INVALID);
        }
        Page<SysNotice> page = lambdaQuery()
                .eq(SysNotice::getStatus, NoticeStatusEnum.PUBLISHED.getCode())
                .eq(type != null, SysNotice::getType, type)
                .orderByDesc(SysNotice::getTop)
                .orderByDesc(SysNotice::getPublishTime)
                .page(new Page<>(pageNum, pageSize));
        return SysNoticeConvert.INSTANCE.toVOList(page.getRecords());
    }

    @Override
    public NoticeDetailVO detail(Long id) {
        return SysNoticeConvert.INSTANCE.toDetailVO(requirePublished(id));
    }

    @Override
    public NoticeDetailVO adminDetail(Long id) {
        // B 端管理详情：任意状态可查
        return SysNoticeConvert.INSTANCE.toDetailVO(requireExists(id));
    }

    @Override
    public PageResult<AdminNoticeVO> adminPage(AdminNoticePageDTO adminNoticePageDTO) {
        // 分页查询：全状态，标题模糊 + 类型/状态筛选
        Page<SysNotice> page = lambdaQuery()
                .like(StringUtils.hasText(adminNoticePageDTO.getKeyword()), SysNotice::getTitle, adminNoticePageDTO.getKeyword())
                .eq(adminNoticePageDTO.getType() != null, SysNotice::getType, adminNoticePageDTO.getType())
                .eq(adminNoticePageDTO.getStatus() != null, SysNotice::getStatus, adminNoticePageDTO.getStatus())
                .orderByDesc(SysNotice::getId)
                .page(new Page<>(adminNoticePageDTO.getPageNum(), adminNoticePageDTO.getPageSize()));
        // 转换为管理VO
        List<AdminNoticeVO> records = SysNoticeConvert.INSTANCE.toAdminVOList(page.getRecords());
        return PageResult.of(page.getTotal(), adminNoticePageDTO.getPageNum(), adminNoticePageDTO.getPageSize(), records);
    }

    @Override
    public void save(NoticeSaveDTO noticeSaveDTO) {
        if (!NoticeTypeEnum.isValid(noticeSaveDTO.getType())) {
            throw new BusinessException(SystemErrorCode.NOTICE_TYPE_INVALID);
        }
        SysNotice sysNotice = SysNoticeConvert.INSTANCE.toEntity(noticeSaveDTO);
        sysNotice.setStatus(NoticeStatusEnum.DRAFT.getCode());
        sysNotice.setTop(false);
        save(sysNotice);
    }

    @Override
    public void update(NoticeSaveDTO noticeSaveDTO) {
        // 校验参数：公告ID不能为空，类型不合法
        if (noticeSaveDTO.getId() == null) {
            throw new BusinessException(SystemErrorCode.NOTICE_ID_REQUIRED);
        }
        if (!NoticeTypeEnum.isValid(noticeSaveDTO.getType())) {
            throw new BusinessException(SystemErrorCode.NOTICE_TYPE_INVALID);
        }
        // 校验草稿状态
        SysNotice sysNotice = requireDraft(noticeSaveDTO.getId());
        sysNotice.setTitle(noticeSaveDTO.getTitle());
        sysNotice.setType(noticeSaveDTO.getType());
        sysNotice.setContent(noticeSaveDTO.getContent());
        updateById(sysNotice);
    }

    @Override
    public void publish(Long id) {
        // 校验已发布状态
        SysNotice sysNotice = requireExists(id);
        // 已发布幂等：重复点发布不报错也不改时间
        if (NoticeStatusEnum.PUBLISHED.getCode().equals(sysNotice.getStatus())) {
            return;
        }
        // 发布：状态变更为已发布，发布时间写入当前时间
        sysNotice.setStatus(NoticeStatusEnum.PUBLISHED.getCode());
        if (sysNotice.getPublishTime() == null) {
            sysNotice.setPublishTime(LocalDateTime.now());
        }
        updateById(sysNotice);
        // 发布后，最新公告缓存失效
        cacheService.evict(CacheConstants.NOTICE_LATEST);
    }

    @Override
    public void offline(Long id) {
        SysNotice sysNotice = requireExists(id);
        sysNotice.setStatus(NoticeStatusEnum.OFFLINE.getCode());
        updateById(sysNotice);
        // 下线后，最新公告缓存失效
        cacheService.evict(CacheConstants.NOTICE_LATEST);
    }

    @Override
    public void toggleTop(Long id, Boolean top) {
        SysNotice sysNotice = requireExists(id);
        sysNotice.setTop(Boolean.TRUE.equals(top));
        updateById(sysNotice);
        // 切换置顶后，最新公告缓存失效
        cacheService.evict(CacheConstants.NOTICE_LATEST);
    }

    @Override
    public void delete(Long id) {
        SysNotice sysNotice = requireDraft(id);
        removeById(sysNotice.getId());
    }


    /** 校验公告存在 */
    private SysNotice requireExists(Long id) {
        SysNotice sysNotice = getById(id);
        if (sysNotice == null) {
            throw new BusinessException(SystemErrorCode.NOTICE_NOT_FOUND);
        }
        return sysNotice;
    }

    /** 仅草稿可编辑/删除（发布过的内容留痕，只能下线） */
    private SysNotice requireDraft(Long id) {
        SysNotice sysNotice = requireExists(id);
        if (!NoticeStatusEnum.DRAFT.getCode().equals(sysNotice.getStatus())) {
            throw new BusinessException(SystemErrorCode.NOTICE_NOT_DRAFT);
        }
        return sysNotice;
    }

    private SysNotice requirePublished(Long id) {
        SysNotice sysNotice = requireExists(id);
        if (!NoticeStatusEnum.PUBLISHED.getCode().equals(sysNotice.getStatus())) {
            throw new BusinessException(SystemErrorCode.NOTICE_NOT_FOUND);
        }
        return sysNotice;
    }
}