package com.txdyx.ai.service;

import com.txdyx.ai.dto.RiskAlertPageDTO;
import com.txdyx.ai.dto.RiskHandleDTO;
import com.txdyx.ai.vo.RiskAlertVO;
import com.txdyx.common.core.PageResult;

import java.util.Map;

/**
 * 风控异常检测 服务
 *
 * @author Alu
 * @date 2026-11-04
 */
public interface RiskDetectService {


    /**
     * 立即扫描全部规则，返回本次新增告警数
     *
     * @return 新增告警数
     */
    int scan();

    /**
     * 告警分页
     *
     * @param riskAlertPageDTO 分页查询参数
     * @return 分页结果集
     */
    PageResult<RiskAlertVO> page(RiskAlertPageDTO riskAlertPageDTO);

    /**
     * 处理告警（忽略 / 处置）
     *
     * @param id 告警 ID
     * @param riskHandleDTO 处理参数DTO
     */
    void handle(Long id, RiskHandleDTO riskHandleDTO);

    /**
     * AI 解读单条告警，返回 {level, advice}
     *
     * @param id 告警 ID
     * @return 解读告警结果
     */
    Map<String, String> aiRead(Long id);
}