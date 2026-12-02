package com.txdyx.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.txdyx.common.constant.CacheConstants;
import com.txdyx.common.core.PageResult;
import com.txdyx.common.util.CacheService;
import com.txdyx.user.convert.SysAgreementConvert;
import com.txdyx.user.dto.*;
import com.txdyx.user.entity.SysAgreement;
import com.txdyx.user.entity.UserAgreementRecord;
import com.txdyx.user.enums.AgreementCodeEnum;
import com.txdyx.user.enums.AgreementStatusEnum;
import com.txdyx.user.enums.UserErrorCode;
import com.txdyx.user.mapper.AgreementSupportMapper;
import com.txdyx.user.mapper.SysAgreementMapper;
import com.txdyx.user.mapper.UserAgreementRecordMapper;
import com.txdyx.user.service.AgreementService;
import com.txdyx.user.vo.AgreementBriefVO;
import com.txdyx.user.vo.AgreementRecordVO;
import com.txdyx.user.vo.AgreementStatVO;
import com.txdyx.user.vo.AgreementVO;
import com.txdyx.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 协议签署 服务实现
 *
 * @author Alu
 * @date 2026-11-13
 */
@Service
@RequiredArgsConstructor
public class AgreementServiceImpl extends ServiceImpl<SysAgreementMapper, SysAgreement> implements AgreementService {

    private final SysAgreementMapper agreementMapper;
    private final UserAgreementRecordMapper recordMapper;
    private final AgreementSupportMapper supportMapper;

    private final CacheService cacheService;

    @Override
    public AgreementVO latest(String code) {
        SysAgreement sysAgreement = publishedOf(code);
        if (sysAgreement == null) {
            throw new BusinessException(UserErrorCode.AGREEMENT_NOT_PUBLISHED);
        }
        return toVO(sysAgreement);
    }

    @Override
    public List<AgreementBriefVO> pendingSigns(Long userId) {
        List<AgreementBriefVO> result = new ArrayList<>();
        // 基础协议：用户协议 + 隐私政策
        List<String> codes = new ArrayList<>();
        codes.add(AgreementCodeEnum.USER_AGREEMENT.getCode());
        codes.add(AgreementCodeEnum.PRIVACY_POLICY.getCode());
        // 审核通过的骑手：骑手协议发布版也需签署（协议更新后进入骑手中心等页面补签）
        if (supportMapper.countActiveRider(userId) > 0) {
            codes.add(AgreementCodeEnum.RIDER_AGREEMENT.getCode());
        }
        for (String code : codes) {
            SysAgreement sysAgreement = publishedOf(code);
            if (sysAgreement == null) {
                continue;
            }
            if (!hasSigned(userId, code, sysAgreement.getVersion())) {
                AgreementBriefVO vo = new AgreementBriefVO();
                vo.setCode(code);
                vo.setVersion(sysAgreement.getVersion());
                vo.setTitle(sysAgreement.getTitle());
                result.add(vo);
            }
        }
        return result;
    }

    @Override
    public void sign(Long userId, AgreementSignDTO agreementSignDTO, String ip) {
        // 检查协议编码是否存在
        if (AgreementCodeEnum.of(agreementSignDTO.getCode()) == null) {
            throw new BusinessException(UserErrorCode.AGREEMENT_CODE_INVALID);
        }
        // 只允许签当前发布版
        SysAgreement sysAgreement = publishedOf(agreementSignDTO.getCode());
        if (sysAgreement == null || !sysAgreement.getVersion().equals(agreementSignDTO.getVersion())) {
            throw new BusinessException(UserErrorCode.AGREEMENT_NOT_PUBLISHED);
        }
        insertRecord(userId, agreementSignDTO.getCode(), sysAgreement.getVersion(), ip);
    }

    @Override
    public PageResult<AgreementVO> page(AdminAgreementPageDTO adminAgreementPageDTO) {
        //分页查询
        Page<SysAgreement> page = new Page<>(adminAgreementPageDTO.getPageNum(), adminAgreementPageDTO.getPageSize());
        LambdaQueryWrapper<SysAgreement> wrapper = new LambdaQueryWrapper<SysAgreement>()
                .eq(StringUtils.hasText(adminAgreementPageDTO.getCode()), SysAgreement::getCode, adminAgreementPageDTO.getCode())
                .orderByDesc(SysAgreement::getCode)
                .orderByDesc(SysAgreement::getId);
        this.page(page,wrapper);
        //转换VO列表
        List<AgreementVO> voList = SysAgreementConvert.INSTANCE.toVOList(page.getRecords());
        //分页结果
        return PageResult.of(page.getTotal(), page.getCurrent(), page.getSize(), voList);
    }

    @Override
    public Long saveDraft(AgreementSaveDTO agreementSaveDTO) {
        SysAgreement sysAgreement;
        if (agreementSaveDTO.getId() != null) {
            sysAgreement = agreementMapper.selectById(agreementSaveDTO.getId());
            if (sysAgreement == null) {
                throw new BusinessException(UserErrorCode.AGREEMENT_NOT_FOUND);
            }
            // 已发布/已下线版本不允许改内容，只能新建下一版
            if (!AgreementStatusEnum.DRAFT.getCode().equals(sysAgreement.getStatus())) {
                throw new BusinessException(UserErrorCode.AGREEMENT_NOT_DRAFT);
            }
            sysAgreement.setTitle(agreementSaveDTO.getTitle());
            sysAgreement.setContent(agreementSaveDTO.getContent());
            agreementMapper.updateById(sysAgreement);
            return sysAgreement.getId();
        }
        // 新建草稿
        sysAgreement = new SysAgreement();
        sysAgreement.setCode(agreementSaveDTO.getCode());
        sysAgreement.setVersion(nextVersion(agreementSaveDTO.getCode()));
        sysAgreement.setTitle(agreementSaveDTO.getTitle());
        sysAgreement.setContent(agreementSaveDTO.getContent());
        sysAgreement.setStatus(AgreementStatusEnum.DRAFT.getCode());
        agreementMapper.insert(sysAgreement);
        return sysAgreement.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void publish(Long id) {
        // 检查协议是否存在
        SysAgreement sysAgreement = agreementMapper.selectById(id);
        if (sysAgreement == null) {
            throw new BusinessException(UserErrorCode.AGREEMENT_NOT_FOUND);
        }
        // 同 code 旧发布版下线
        SysAgreement old = publishedOf(sysAgreement.getCode());
        if (old != null && !old.getId().equals(sysAgreement.getId())) {
            old.setStatus(AgreementStatusEnum.OFFLINE.getCode());
            agreementMapper.updateById(old);
        }
        sysAgreement.setStatus(AgreementStatusEnum.PUBLISHED.getCode());
        agreementMapper.updateById(sysAgreement);
        cacheService.bumpVersion(CacheConstants.AGREEMENT_VER);
    }

    @Override
    public PageResult<AgreementRecordVO> recordPage(AdminAgreementRecordPageDTO adminAgreementRecordPageDTO) {
        String version = StringUtils.hasText(adminAgreementRecordPageDTO.getVersion()) ? adminAgreementRecordPageDTO.getVersion() : defaultVersionOf(adminAgreementRecordPageDTO.getCode());
        Page<AgreementRecordVO> page = supportMapper.selectRecordPage(
                new Page<>(adminAgreementRecordPageDTO.getPageNum(), adminAgreementRecordPageDTO.getPageSize()),
                adminAgreementRecordPageDTO.getCode(), version);
        return PageResult.of(page.getTotal(), page.getCurrent(), page.getSize(), page.getRecords());
    }

    @Override
    public AgreementStatVO stat(AdminAgreementRecordStatDTO adminAgreementRecordStatDTO) {
        // 检查协议是否存在
        AgreementCodeEnum codeEnum = AgreementCodeEnum.of(adminAgreementRecordStatDTO.getCode());
        if (codeEnum == null) {
            throw new BusinessException(UserErrorCode.AGREEMENT_CODE_INVALID);
        }
        String version = StringUtils.hasText(adminAgreementRecordStatDTO.getVersion()) ? adminAgreementRecordStatDTO.getVersion() : defaultVersionOf(codeEnum.getCode());
        AgreementStatVO vo = new AgreementStatVO();
        vo.setCode(codeEnum.getCode());
        vo.setTitle(codeEnum.getTitle());
        vo.setVersion(version);
        vo.setRequiredCount(AgreementCodeEnum.RIDER_AGREEMENT.getCode().equals(codeEnum.getCode())
                ? supportMapper.countRequiredRiders() : supportMapper.countRequiredUsers());
        vo.setSignedCount(version == null ? 0L : supportMapper.countSigned(codeEnum.getCode(), version));
        vo.setSignRate(vo.getRequiredCount() == null || vo.getRequiredCount() == 0 ? 0.0
                : Math.round(vo.getSignedCount() * 1000.0 / vo.getRequiredCount()) / 1000.0);
        return vo;
    }

    @Override
    public void signAtRegister(Long userId, String ip) {
        for (String code : List.of(AgreementCodeEnum.USER_AGREEMENT.getCode(),
                AgreementCodeEnum.PRIVACY_POLICY.getCode())) {
            SysAgreement sysAgreement = publishedOf(code);
            if (sysAgreement != null) {
                insertRecord(userId, code, sysAgreement.getVersion(), ip);
            }
        }
    }

    /** 当前发布版（无则 null），带缓存（版本号失效） */
    private SysAgreement publishedOf(String code) {
        String key = cacheService.versionedKey(CacheConstants.AGREEMENT_VER,
                CacheConstants.PREFIX + "agreement:pub:" + code);
        return cacheService.getOrLoad(key, CacheConstants.DICT_TTL, () ->
                agreementMapper.selectOne(new LambdaQueryWrapper<SysAgreement>()
                        .eq(SysAgreement::getCode, code)
                        .eq(SysAgreement::getStatus, AgreementStatusEnum.PUBLISHED.getCode())
                        .last("LIMIT 1")));
    }

    /** 未传版本时的默认口径：当前发布版；无发布版取最新一条（此时已签数自然为 0） */
    private String defaultVersionOf(String code) {
        SysAgreement sysAgreement = publishedOf(code);
        if (sysAgreement != null) {
            return sysAgreement.getVersion();
        }
        sysAgreement = agreementMapper.selectOne(new LambdaQueryWrapper<SysAgreement>()
                .eq(SysAgreement::getCode, code)
                .orderByDesc(SysAgreement::getId)
                .last("LIMIT 1"));
        return sysAgreement == null ? null : sysAgreement.getVersion();
    }

    private boolean hasSigned(Long userId, String code, String version) {
        return recordMapper.selectCount(new LambdaQueryWrapper<UserAgreementRecord>()
                .eq(UserAgreementRecord::getUserId, userId)
                .eq(UserAgreementRecord::getAgreementCode, code)
                .eq(UserAgreementRecord::getAgreementVersion, version)) > 0;
    }

    /** 插签署记录，唯一键冲突视为幂等成功 */
    private void insertRecord(Long userId, String code, String version, String ip) {
        try {
            UserAgreementRecord r = new UserAgreementRecord();
            r.setUserId(userId);
            r.setAgreementCode(code);
            r.setAgreementVersion(version);
            r.setClientIp(ip);
            recordMapper.insert(r);
        } catch (DuplicateKeyException e) {
            // 已签过，幂等
        }
    }

    /** 下一版本号：v{max+1}.0（取含软删的历史最大版本号，避免删除旧版后重号撞唯一键） */
    private String nextVersion(String code) {
        Long maxNo = supportMapper.selectMaxVersionNo(code);
        return "v" + (maxNo == null ? 1 : maxNo + 1) + ".0";
    }

    private AgreementVO toVO(SysAgreement sysAgreement) {
        AgreementVO vo = new AgreementVO();
        vo.setId(sysAgreement.getId());
        vo.setCode(sysAgreement.getCode());
        vo.setVersion(sysAgreement.getVersion());
        vo.setTitle(sysAgreement.getTitle());
        vo.setContent(sysAgreement.getContent());
        vo.setStatus(sysAgreement.getStatus());
        vo.setCreatedAt(sysAgreement.getCreatedAt());
        return vo;
    }
}