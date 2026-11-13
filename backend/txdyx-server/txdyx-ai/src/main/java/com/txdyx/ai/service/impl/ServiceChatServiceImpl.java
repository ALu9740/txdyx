package com.txdyx.ai.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.txdyx.ai.client.DashScopeClient;
import com.txdyx.ai.dto.ChatSendDTO;
import com.txdyx.ai.entity.AiChatMessage;
import com.txdyx.ai.entity.AiManualTicket;
import com.txdyx.ai.entity.SysAiConfig;
import com.txdyx.ai.enums.ManualTicketStatusEnum;
import com.txdyx.ai.mapper.AiChatMessageMapper;
import com.txdyx.ai.mapper.AiManualTicketMapper;
import com.txdyx.ai.mapper.AiSupportMapper;
import com.txdyx.ai.service.AiConfigService;
import com.txdyx.ai.service.ServiceChatService;
import com.txdyx.ai.vo.ChatMessageVO;
import com.txdyx.ai.vo.ManualTicketVO;
import com.txdyx.ai.vo.OrderBriefVO;
import com.txdyx.ai.vo.UserBriefVO;
import com.txdyx.common.exception.BusinessException;
import com.txdyx.ai.enums.AiErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 智能客服 服务实现
 *
 * @author Alu
 * @date 2026-11-04
 */
@Service
@RequiredArgsConstructor
public class ServiceChatServiceImpl implements ServiceChatService {

    private static final String SCENE = "SERVICE_CHAT";
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final String[] STATUS_TEXT = {"待支付", "待接单", "已接单", "配送中", "已送达", "已完成", "已取消"};

    private static final String SYSTEM_PROMPT = """
            你是校园代取快递平台"同学带一下"的智能客服"小A"，服务对象是在校学生。回答要求：
            1. 口语化、简短（一般 3 句话以内），可以用短句分点，但不要长篇大论；
            2. 只回答与平台业务相关的问题；无关问题礼貌拉回；
            3. 不确定的问题引导用户联系管理员，不要编造规则；
            4. 涉及用户自己的订单时，优先参考下方提供的"该用户最近订单"信息回答。
            平台业务知识：
            - 发单：首页点"发布代取单"，依次填取件驿站、快递取件码、送达宿舍（区/楼栋/楼层/房间四级）、\
            期望送达时间（立即配送=1小时内，或预约今天/明天/后天）、赏金（0.01~100 元，从钱包余额扣除）；
            - 赏金结算：发单时从发单人钱包扣赏金，骑手送达且订单完成后结算给骑手；发单前请确保钱包余额充足，\
            余额不足需先充值；
            - 订单取消：待接单状态可免费取消，赏金退回钱包；骑手已接单后取消会扣除部分赏金作为骑手补偿；\
            已配送中的订单无法自行取消，请联系管理员；
            - 骑手：在"我的-骑手中心"提交申请，上传学生证照片，管理员审核通过后即可在接单大厅抢单；
            - 钱包：支持模拟充值（后续接入微信/支付宝）、提现；所有收支可在"我的钱包"查流水；
            - 送达时间：立即配送预计 1 小时内送达；预约配送可选未来 3 天内的时间。""";

    private final AiConfigService aiConfigService;
    private final DashScopeClient dashScopeClient;
    private final AiChatMessageMapper aiChatMessageMapper;
    private final AiSupportMapper aiSupportMapper;
    private final AiManualTicketMapper ticketMapper;

    @Override
    public String chat(ChatSendDTO chatSendDTO) {
        // 当前登录用户
        Long userId = StpUtil.getLoginIdAsLong();
        // 消息内容
        String message = chatSendDTO.getMessage();
        // 转人工期间：消息照常入库供人工客服查看，不做任何自动回复（返回 null），
        // 工单关闭后自动恢复正常 AI 对话
        if (myManual(userId) != null) {
            AiChatMessage userMsg = new AiChatMessage();
            userMsg.setUserId(userId);
            userMsg.setScene(SCENE);
            userMsg.setRole("user");
            userMsg.setContent(message);
            userMsg.setSender("USER");
            aiChatMessageMapper.insert(userMsg);
            return null;
        }

        // 获取默认配置
        SysAiConfig config = aiConfigService.getDefaultConfig();

        // 组装上下文：用户信息 + 最近 5 条订单 + 最近 10 轮对话
        List<Map<String, String>> messages = new ArrayList<>();
        messages.add(Map.of("role", "system", "content", SYSTEM_PROMPT + "\n" + buildUserContext(userId)));

        List<AiChatMessage> recent = listRecent(userId, 10);
        // 历史按时间正序追加
        for (int i = recent.size() - 1; i >= 0; i--) {
            AiChatMessage m = recent.get(i);
            messages.add(Map.of("role", m.getRole(), "content", m.getContent()));
        }
        messages.add(Map.of("role", "user", "content", message));

        String reply = dashScopeClient.chat(config, messages, 0.5, false);
        if (!StringUtils.hasText(reply)) {
            throw new BusinessException(AiErrorCode.AI_CALL_FAILED);
        }

        // 保存对话记录
        AiChatMessage userMsg = new AiChatMessage();
        userMsg.setUserId(userId);
        userMsg.setScene(SCENE);
        userMsg.setRole("user");
        userMsg.setContent(message);
        userMsg.setSender("USER");
        aiChatMessageMapper.insert(userMsg);

        AiChatMessage aiMsg = new AiChatMessage();
        aiMsg.setUserId(userId);
        aiMsg.setScene(SCENE);
        aiMsg.setRole("assistant");
        aiMsg.setContent(reply);
        aiMsg.setSender("AI");
        aiChatMessageMapper.insert(aiMsg);

        return reply;
    }

    @Override
    public List<ChatMessageVO> history(Long userId) {
        // 最近 50 条（按 id 倒序，即时间正序）
        List<AiChatMessage> recent = listRecent(userId, 50);
        // 转换为 VO
        List<ChatMessageVO> vos = new ArrayList<>();
        // 倒序存储 → 正序返回
        for (int i = recent.size() - 1; i >= 0; i--) {
            AiChatMessage m = recent.get(i);
            ChatMessageVO vo = new ChatMessageVO();
            vo.setRole(m.getRole());
            vo.setContent(m.getContent());
            vo.setCreatedAt(m.getCreatedAt());
            vo.setSender(m.getSender());
            vos.add(vo);
        }
        return vos;
    }

    @Override
    public ManualTicketVO requestManual(Long userId) {
        // 幂等：已有未关闭工单直接返回
        ManualTicketVO exist = myManual(userId);
        if (exist != null) {
            return exist;
        }
        // 记录用户最近一条诉求，B 端列表直接可见
        AiChatMessage lastUser = aiChatMessageMapper.selectOne(new LambdaQueryWrapper<AiChatMessage>()
                .eq(AiChatMessage::getUserId, userId)
                .eq(AiChatMessage::getScene, SCENE)
                .eq(AiChatMessage::getRole, "user")
                .orderByDesc(AiChatMessage::getId)
                .last("LIMIT 1"));
        AiManualTicket ticket = new AiManualTicket();
        ticket.setUserId(userId);
        ticket.setStatus(ManualTicketStatusEnum.PENDING.getCode());
        ticket.setLastRemark(lastUser == null ? null : lastUser.getContent());
        ticketMapper.insert(ticket);
        return myManual(userId);
    }

    @Override
    public ManualTicketVO myManual(Long userId) {
        AiManualTicket ticket = ticketMapper.selectOne(new LambdaQueryWrapper<AiManualTicket>()
                .eq(AiManualTicket::getUserId, userId)
                .lt(AiManualTicket::getStatus, ManualTicketStatusEnum.CLOSED.getCode())
                .orderByDesc(AiManualTicket::getId)
                .last("LIMIT 1"));
        if (ticket == null) {
            return null;
        }
        ManualTicketVO vo = new ManualTicketVO();
        vo.setId(ticket.getId());
        vo.setUserId(ticket.getUserId());
        vo.setStatus(ticket.getStatus());
        return vo;
    }

    /** 最近 limit 条（按 id 倒序） */
    private List<AiChatMessage> listRecent(Long userId, int limit) {
        return aiChatMessageMapper.selectList(new LambdaQueryWrapper<AiChatMessage>()
                .eq(AiChatMessage::getUserId, userId)
                .eq(AiChatMessage::getScene, SCENE)
                .orderByDesc(AiChatMessage::getId)
                .last("LIMIT " + limit));
    }

    /** 用户上下文：昵称 + 宿舍 + 最近订单 */
    private String buildUserContext(Long userId) {
        UserBriefVO user = aiSupportMapper.selectUserBrief(userId);
        if (user == null) {
            return "（用户信息不可用）";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("该用户信息：昵称 ").append(user.getNickname());
        if (StringUtils.hasText(user.getDormPath())) {
            sb.append("，绑定宿舍 ").append(user.getDormPath());
        }
        sb.append("，累计下单 ").append(user.getOrderCount()).append(" 单。");

        List<OrderBriefVO> orders = aiSupportMapper.selectUserRecentOrders(userId, 5);
        if (!orders.isEmpty()) {
            sb.append("\n该用户最近订单：");
            for (OrderBriefVO o : orders) {
                int status = o.getStatus() == null ? 0 : Math.min(Math.max(o.getStatus(), 0), 6);
                sb.append("\n- 单号 ").append(o.getOrderNo())
                        .append("：").append(o.getStationName())
                        .append("，赏金 ").append(o.getBounty()).append(" 元")
                        .append("，状态 ").append(STATUS_TEXT[status]);
                if (o.getCreateTime() != null) {
                    sb.append("，下单于 ").append(o.getCreateTime().format(TIME_FMT));
                }
            }
        } else {
            sb.append("\n该用户暂无订单记录。");
        }
        return sb.toString();
    }
}