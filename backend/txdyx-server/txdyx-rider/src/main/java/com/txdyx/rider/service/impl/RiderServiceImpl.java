package com.txdyx.rider.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.txdyx.common.core.PageResult;
import com.txdyx.common.exception.BusinessException;
import com.txdyx.common.util.MinioUtils;
import com.txdyx.rider.dto.RiderApplyDTO;
import com.txdyx.rider.dto.RiderPageDTO;
import com.txdyx.rider.dto.RiderStatusDTO;
import com.txdyx.rider.entity.Rider;
import com.txdyx.rider.enums.RiderAuditStatusEnum;
import com.txdyx.rider.enums.RiderErrorCode;
import com.txdyx.rider.enums.RiderStatusEnum;
import com.txdyx.rider.mapper.RiderMapper;
import com.txdyx.rider.mapper.RiderSupportMapper;
import com.txdyx.rider.service.RiderService;
import com.txdyx.rider.vo.AdminRiderVO;
import com.txdyx.rider.vo.RiderInfoVO;
import com.txdyx.rider.vo.RiderUploadVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 骑手 服务实现
 *
 * @author Alu
 * @date 2026-10-16
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RiderServiceImpl extends ServiceImpl<RiderMapper, Rider> implements RiderService {

    private final RiderSupportMapper riderSupportMapper;
    private final MinioUtils minioUtils;

    @Override
    public void apply(RiderApplyDTO riderApplyDTO) {
        // 当前用户ID
        Long userId = StpUtil.getLoginIdAsLong();
        // 查询当前用户是否已申请骑手
        Rider existing = lambdaQuery().eq(Rider::getUserId, userId).one();
        // 被驳回可重新提交：更新材料，回滚审核相关字段
        if (existing != null) {
            if (RiderAuditStatusEnum.PENDING.getCode().equals(existing.getAuditStatus())) {
                throw new BusinessException(RiderErrorCode.ALREADY_APPLIED);
            }
            if (RiderAuditStatusEnum.APPROVED.getCode().equals(existing.getAuditStatus())) {
                if (RiderStatusEnum.NORMAL.getCode().equals(existing.getStatus())) {
                    throw new BusinessException(RiderErrorCode.ALREADY_RIDER);
                }
                throw new BusinessException(RiderErrorCode.RIDER_DISABLED);
            }
            // 被驳回重新提交：更新材料，回滚审核相关字段
            lambdaUpdate()
                    .set(Rider::getRealName, riderApplyDTO.getRealName())
                    .set(Rider::getIdCardPhoto, riderApplyDTO.getIdCardPhoto())
                    .set(Rider::getApplicationTime, LocalDateTime.now())
                    .set(Rider::getAuditStatus, RiderAuditStatusEnum.PENDING.getCode())
                    .set(Rider::getAuditUserId, null)
                    .set(Rider::getAuditTime, null)
                    .set(Rider::getAuditRemark, null)
                    .eq(Rider::getId, existing.getId())
                    .update();
            return;
        }
        // 首次申请
        Rider rider = new Rider();
        rider.setUserId(userId);
        rider.setRealName(riderApplyDTO.getRealName());
        rider.setIdCardPhoto(riderApplyDTO.getIdCardPhoto());
        rider.setCreditScore(100);
        rider.setAcceptCount(0);
        rider.setAuditStatus(RiderAuditStatusEnum.PENDING.getCode());
        rider.setApplicationTime(LocalDateTime.now());
        rider.setStatus(RiderStatusEnum.NORMAL.getCode());
        try {
            save(rider);
        } catch (DuplicateKeyException e) {
            // uk_user_id 兜底：并发下重复申请
            throw new BusinessException(RiderErrorCode.ALREADY_APPLIED);
        }
    }

    @Override
    public RiderInfoVO myRiderInfo() {
        // 当前用户ID
        Long userId = StpUtil.getLoginIdAsLong();
        // 查询当前用户是否已申请骑手
        Rider rider = lambdaQuery().eq(Rider::getUserId, userId).one();
        if (rider == null) {
            return null;
        }
        RiderInfoVO vo = new RiderInfoVO();
        vo.setAuditStatus(rider.getAuditStatus());
        vo.setAuditRemark(rider.getAuditRemark());
        vo.setStatus(rider.getStatus());
        vo.setRealName(rider.getRealName());
        vo.setCreditScore(rider.getCreditScore());
        vo.setAcceptCount(rider.getAcceptCount());
        vo.setApplicationTime(rider.getApplicationTime());
        vo.setAuditTime(rider.getAuditTime());
        return vo;
    }

    @Override
    public RiderUploadVO uploadIdCardPhoto(MultipartFile file) {
        // 获取文件类型
        String contentType = file.getContentType();
        // 校验文件类型
        if (contentType == null || !(contentType.equals("image/jpeg") || contentType.equals("image/png"))) {
            throw new BusinessException(RiderErrorCode.PHOTO_INVALID);
        }
        // 校验文件大小
        if (file.getSize() > 5 * 1024 * 1024) {
            throw new BusinessException(RiderErrorCode.PHOTO_INVALID);
        }
        String objectName = minioUtils.upload(file, "idcard");
        RiderUploadVO vo = new RiderUploadVO();
        vo.setObjectName(objectName);
        vo.setPreviewUrl(minioUtils.getPreviewUrl(objectName));
        return vo;
    }

    @Override
    public PageResult<AdminRiderVO> adminPage(RiderPageDTO riderPageDTO) {
        // 初始化分页
        Page<AdminRiderVO> page = new Page<>(riderPageDTO.getPageNum(), riderPageDTO.getPageSize());
        // 执行分页查询
        IPage<AdminRiderVO> result = riderSupportMapper.selectRiderPage(page, riderPageDTO);
        // 转换为 VO 列表
        List<AdminRiderVO> records = result.getRecords();
        // 转换学生证照片预览URL
        records.forEach(vo -> vo.setIdCardPhoto(minioUtils.getPreviewUrl(vo.getIdCardPhoto())));
        return PageResult.of(result.getTotal(), result.getCurrent(), result.getSize(), records);
    }

    @Override
    public void approve(Long id) {
        // 校验骑手记录存在
        Rider rider = requireRider(id);
        checkPending(rider);
        lambdaUpdate()
                .set(Rider::getAuditStatus, RiderAuditStatusEnum.APPROVED.getCode())
                .set(Rider::getAuditUserId, StpUtil.getLoginIdAsLong())
                .set(Rider::getAuditTime, LocalDateTime.now())
                .eq(Rider::getId, id)
                .update();
    }

    @Override
    public void reject(Long id, String remark) {
        // 校验骑手记录存在
        Rider rider = requireRider(id);
        checkPending(rider);
        lambdaUpdate()
                .set(Rider::getAuditStatus, RiderAuditStatusEnum.REJECTED.getCode())
                .set(Rider::getAuditUserId, StpUtil.getLoginIdAsLong())
                .set(Rider::getAuditTime, LocalDateTime.now())
                .set(Rider::getAuditRemark, remark)
                .eq(Rider::getId, id)
                .update();
    }

    @Override
    public void updateStatus(Long id, RiderStatusDTO riderStatusDTO) {
        // 校验骑手记录存在
        Rider rider = requireRider(id);
        // 仅审核通过的骑手可禁用/启用
        if (!RiderAuditStatusEnum.APPROVED.getCode().equals(rider.getAuditStatus())) {
            throw new BusinessException(RiderErrorCode.AUDIT_STATUS_ERROR);
        }
        lambdaUpdate()
                .set(Rider::getStatus, riderStatusDTO.getStatus())
                .eq(Rider::getId, id)
                .update();
    }


    /**
     * 校验骑手记录存在
     */
    private Rider requireRider(Long id) {
        Rider rider = getById(id);
        if (rider == null) {
            throw new BusinessException(RiderErrorCode.RIDER_NOT_FOUND);
        }
        return rider;
    }

    /**
     * 校验处于待审核状态
     */
    private void checkPending(Rider rider) {
        if (!RiderAuditStatusEnum.PENDING.getCode().equals(rider.getAuditStatus())) {
            throw new BusinessException(RiderErrorCode.AUDIT_STATUS_ERROR);
        }
    }
}