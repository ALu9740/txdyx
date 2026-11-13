package com.txdyx.ai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.txdyx.ai.dto.AdminManualPageDTO;
import com.txdyx.ai.entity.AiChatMessage;
import com.txdyx.ai.entity.AiManualTicket;
import com.txdyx.ai.enums.AiErrorCode;
import com.txdyx.ai.enums.ManualTicketStatusEnum;
import com.txdyx.ai.mapper.AiChatMessageMapper;
import com.txdyx.ai.mapper.AiManualTicketMapper;
import com.txdyx.ai.mapper.AiSupportMapper;
import com.txdyx.ai.service.ManualServiceService;
import com.txdyx.ai.vo.ChatMessageVO;
import com.txdyx.ai.vo.ManualTicketVO;
import com.txdyx.common.core.PageResult;
import com.txdyx.common.exception.BusinessException;
import cn.dev33.satoken.stp.StpUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 人工客服工单 服务实现
 *
 * @author Alu
 * @date 2026-11-06
 */
@Service
@RequiredArgsConstructor
public class ManualServiceServiceImpl implements ManualServiceService {

    private static final String SCENE = "SERVICE_CHAT";

    private final AiManualTicketMapper ticketMapper;
    private final AiChatMessageMapper chatMessageMapper;
    private final AiSupportMapper aiSupportMapper;

    @Override
    public PageResult<ManualTicketVO> page(AdminManualPageDTO adminManualPageDTO) {
        Page<ManualTicketVO> page = new Page<>(adminManualPageDTO.getPageNum(), adminManualPageDTO.getPageSize());
        IPage<ManualTicketVO> result = aiSupportMapper.selectTicketPage(
                page, adminManualPageDTO.getStatus(), adminManualPageDTO.getKeyword(), adminManualPageDTO.getHandler());
        return PageResult.of(result.getTotal(), result.getCurrent(), result.getSize(), result.getRecords());
    }

    @Override
    public List<ChatMessageVO> messages(Long ticketId) {
        AiManualTicket ticket = requireTicket(ticketId);
        List<AiChatMessage> recent = chatMessageMapper.selectList(new LambdaQueryWrapper<AiChatMessage>()
                .eq(AiChatMessage::getUserId, ticket.getUserId())
                .eq(AiChatMessage::getScene, SCENE)
                .orderByDesc(AiChatMessage::getId)
                .last("LIMIT 50"));
        // 倒序存储 → 正序返回
        List<ChatMessageVO> vos = new ArrayList<>();
        for (int i = recent.size() - 1; i >= 0; i--) {
            AiChatMessage m = recent.get(i);
            ChatMessageVO vo = new ChatMessageVO();
            vo.setRole(m.getRole());
            vo.setSender(m.getSender());
            vo.setContent(m.getContent());
            vo.setCreatedAt(m.getCreatedAt());
            vos.add(vo);
        }
        return vos;
    }

    @Override
    public void reply(Long ticketId, String content) {
        AiManualTicket ticket = requireTicket(ticketId);
        if (ManualTicketStatusEnum.CLOSED.getCode().equals(ticket.getStatus())) {
            throw new BusinessException(AiErrorCode.MANUAL_TICKET_CLOSED);
        }
        AiChatMessage msg = new AiChatMessage();
        msg.setUserId(ticket.getUserId());
        msg.setScene(SCENE);
        msg.setRole("assistant");
        msg.setSender("ADMIN");
        msg.setContent(content);
        chatMessageMapper.insert(msg);

        // 待介入 → 处理中；记录处理人与时间
        ticket.setStatus(ManualTicketStatusEnum.PROCESSING.getCode());
        ticket.setHandledBy(StpUtil.getLoginIdAsLong());
        ticket.setHandledAt(LocalDateTime.now());
        ticketMapper.updateById(ticket);
    }

    @Override
    public void close(Long ticketId) {
        AiManualTicket ticket = requireTicket(ticketId);
        ticket.setStatus(ManualTicketStatusEnum.CLOSED.getCode());
        ticket.setHandledBy(StpUtil.getLoginIdAsLong());
        ticket.setHandledAt(LocalDateTime.now());
        ticketMapper.updateById(ticket);
    }

    private AiManualTicket requireTicket(Long ticketId) {
        AiManualTicket ticket = ticketMapper.selectById(ticketId);
        if (ticket == null) {
            throw new BusinessException(AiErrorCode.MANUAL_TICKET_NOT_FOUND);
        }
        return ticket;
    }
}