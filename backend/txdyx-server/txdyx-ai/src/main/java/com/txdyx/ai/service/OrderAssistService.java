package com.txdyx.ai.service;

import com.txdyx.ai.dto.OrderAssistDTO;
import com.txdyx.ai.vo.OrderAssistVO;

/**
 * 发单助手 服务
 *
 * @author Alu
 * @date 2026-11-04
 */
public interface OrderAssistService {

    /**
     * 一句话解析发单信息并对齐系统 ID
     *
     * @param orderAssistDTO 发单助手请求参数
     */
    OrderAssistVO parse(OrderAssistDTO orderAssistDTO);
}