package com.txdyx.user.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.txdyx.common.core.PageResult;
import com.txdyx.user.dto.*;
import com.txdyx.user.entity.SysAgreement;
import com.txdyx.user.vo.AgreementBriefVO;
import com.txdyx.user.vo.AgreementRecordVO;
import com.txdyx.user.vo.AgreementStatVO;
import com.txdyx.user.vo.AgreementVO;

import java.util.List;

/**
 * 协议签署 服务
 *
 * @author Alu
 * @date 2026-11-13
 */
public interface AgreementService extends IService<SysAgreement> {

    /**
     * C 端：按编码取当前发布协议（免登录）
     *
     * @param code 协议编码
     * @return 协议详情
     */
    AgreementVO latest(String code);

    /**
     * C 端：当前用户未签署的用户协议/隐私政策发布版（空=不用弹窗）
     *
     * @param userId 用户 ID
     * @return 待签协议列表
     */
    List<AgreementBriefVO> pendingSigns(Long userId);

    /**
     * C 端：签署（登录态，幂等），ip 用于留痕
     *
     * @param userId 用户 ID
     * @param agreementSignDTO 签署协议DTO
     * @param ip IP 地址
         */
    void sign(Long userId, AgreementSignDTO agreementSignDTO, String ip);


    /**
     * 管理端：协议版本分页
     *
     * @param adminAgreementPageDTO 分页查询参数
     * @return 分页结果
     */
    PageResult<AgreementVO> page(AdminAgreementPageDTO adminAgreementPageDTO);

    /**
     * 管理端：保存草稿（新建自动生成下一版本号）
     *
     * @param agreementSaveDTO 保存协议DTO
     * @return 协议 ID
     */
    Long saveDraft(AgreementSaveDTO agreementSaveDTO);

    /**
     * 管理端：发布（旧发布版自动下线）
     *
     * @param id 协议 ID
     */
    void publish(Long id);

    /**
     * 管理端：签署名单分页
     *
     * @param adminAgreementRecordPageDTO 分页查询参数
     * @return 分页结果
     */
    PageResult<AgreementRecordVO> recordPage(AdminAgreementRecordPageDTO adminAgreementRecordPageDTO);

    /**
     * 管理端：签署统计（应签/已签/签署率）
     *
     * @param adminAgreementRecordStatDTO 统计参数
     * @return 统计结果
     */
    AgreementStatVO stat(AdminAgreementRecordStatDTO adminAgreementRecordStatDTO);

    /**
     * 注册场景：给新用户补签署当前发布版（协议未发布则跳过），在注册事务内调用
     */
    void signAtRegister(Long userId, String ip);
}