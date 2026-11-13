package com.txdyx.ai.service;

import com.txdyx.ai.dto.AdminManualPageDTO;
import com.txdyx.ai.vo.ChatMessageVO;
import com.txdyx.ai.vo.ManualTicketVO;
import com.txdyx.common.core.PageResult;

import java.util.List;

/**
 * 人工客服工单 服务
 *
 * @author Alu
 * @date 2026-11-06
 */
public interface ManualServiceService {

    /**
     * 工单分页查询
     *
     * @param adminManualPageDTO 分页查询参数
     * @return 分页查询结果
     */
    PageResult<ManualTicketVO> page(AdminManualPageDTO adminManualPageDTO);

    /**
     * 工单用户最近 50 条对话（时间正序）
     *
     * @param ticketId 工单ID
     * @return 对话列表
     */
    List<ChatMessageVO> messages(Long ticketId);

    /**
     * 管理员回复：插入 ADMIN 消息并把待介入工单推进为处理中
     *
     * @param ticketId 工单ID
     * @param content 回复内容
     */
    void reply(Long ticketId, String content);

    /**
     * 关闭工单
     *
     * @param ticketId 工单ID
     */
    void close(Long ticketId);
}