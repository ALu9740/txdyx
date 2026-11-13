package com.txdyx.ai.service;

import com.txdyx.ai.dto.ChatSendDTO;
import com.txdyx.ai.vo.ChatMessageVO;
import com.txdyx.ai.vo.ManualTicketVO;

import java.util.List;

/**
 * 智能客服 服务
 *
 * @author Alu
 * @date 2026-11-04
 */
public interface ServiceChatService {

    /**
     * 发送消息，返回助手回复
     *
     * @param chatSendDTO 消息内容
     * @return 助手回复
     */
    String chat(ChatSendDTO chatSendDTO);

    /**
     * 最近 50 条历史（时间正序）
     *
     * @param userId 用户ID
     * @return 最近 50 条历史（时间正序）
     */
    List<ChatMessageVO> history(Long userId);

    /**
     * 提交转人工（已有未关闭工单则幂等返回该工单）
     *
     * @param userId 用户ID
     * @return 工单信息
     */
    ManualTicketVO requestManual(Long userId);

    /**
     * 获取我的未关闭工单，无则返回 null
     *
     * @param userId 用户ID
     * @return 工单信息
     */
    ManualTicketVO myManual(Long userId);
}