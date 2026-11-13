package com.txdyx.ai.service;

import com.txdyx.ai.dto.AdminAiConfigPageDTO;
import com.txdyx.ai.dto.AiConfigSaveDTO;
import com.txdyx.ai.dto.AiConfigStatusUpdateDTO;
import com.txdyx.ai.entity.SysAiConfig;
import com.txdyx.ai.vo.AiConfigVO;
import com.txdyx.common.core.PageResult;

/**
 * AI 模型配置 服务
 *
 * @author Alu
 * @date 2026-11-04
 */
public interface AiConfigService {

    /**
     * 分页查询 （keyword 模型标识/展示名称）
     *
     * @param adminAiConfigPageDTO 分页参数
     * @return 管理端AI配置 VO 分页结果集
     */
    PageResult<AiConfigVO> page(AdminAiConfigPageDTO adminAiConfigPageDTO);

    /**
     * 新增 / 编辑 AI 模型配置
     *
     * @param aiConfigSaveDTO  AI 模型配置保存 DTO
     */
    void save(AiConfigSaveDTO aiConfigSaveDTO);

    /**
     * 更新 AI 模型配置状态
     *
     * @param id 模型配置 ID
     * @param aiConfigStatusUpdateDTO 状态更新 DTO
     */
    void updateStatus(Long id, AiConfigStatusUpdateDTO aiConfigStatusUpdateDTO);

    /**
     * 设为默认模型
     *
     * @param id 模型配置 ID
     */
    void setDefault(Long id);

    /**
     * 测试连通性，返回提示文本
     *
     * @param id 模型配置 ID
     * @return 测试结果提示文本
     */
    String test(Long id);

    /**
     * 取当前默认（或任意启用中）的模型配置，无可用配置抛业务异常
     */
    SysAiConfig getDefaultConfig();
}