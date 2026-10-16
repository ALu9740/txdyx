package com.txdyx.rider.service;

import com.txdyx.common.core.PageResult;
import com.txdyx.rider.dto.RiderApplyDTO;
import com.txdyx.rider.dto.RiderPageDTO;
import com.txdyx.rider.dto.RiderStatusDTO;
import com.txdyx.rider.vo.AdminRiderVO;
import com.txdyx.rider.vo.RiderInfoVO;
import com.txdyx.rider.vo.RiderUploadVO;
import org.springframework.web.multipart.MultipartFile;

/**
 * 骑手 服务接口
 *
 * @author Alu
 * @date 2026-10-16
 */
public interface RiderService {

    /**
     * 提交骑手申请（被驳回可重新提交）
     *
     * @param riderApplyDTO 申请材料
     */
    void apply(RiderApplyDTO riderApplyDTO);

    /**
     * 当前用户的骑手状态（未申请过返回 null）
     *
     * @return 骑手信息
     */
    RiderInfoVO myRiderInfo();

    /**
     * 上传学生证照片
     *
     * @param file 图片文件
     * @return objectName + 预览URL
     */
    RiderUploadVO uploadIdCardPhoto(MultipartFile file);

    /**
     * 骑手分页联表查询（管理端）
     *
     * @param riderPageDTO 查询条件
     * @return 分页结果
     */
    PageResult<AdminRiderVO> adminPage(RiderPageDTO riderPageDTO);

    /**
     * 审核通过（管理端）
     *
     * @param id 骑手记录ID
     */
    void approve(Long id);

    /**
     * 审核驳回（管理端）
     *
     * @param id     骑手记录ID
     * @param remark 驳回原因
     */
    void reject(Long id, String remark);

    /**
     * 禁用/启用骑手（管理端，仅审核通过的骑手可操作）
     *
     * @param id            骑手记录ID
     * @param riderStatusDTO 目标状态
     */
    void updateStatus(Long id, RiderStatusDTO riderStatusDTO);
}