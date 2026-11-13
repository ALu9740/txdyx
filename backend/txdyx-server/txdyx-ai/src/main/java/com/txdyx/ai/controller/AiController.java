package com.txdyx.ai.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.txdyx.ai.dto.ChatSendDTO;
import com.txdyx.ai.dto.OrderAssistDTO;
import com.txdyx.ai.service.OrderAssistService;
import com.txdyx.ai.service.ServiceChatService;
import com.txdyx.ai.vo.ChatMessageVO;
import com.txdyx.ai.vo.ManualTicketVO;
import com.txdyx.ai.vo.OrderAssistVO;
import com.txdyx.common.core.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * C 端 AI 控制器：发单助手 / 智能客服
 *
 * @author Alu
 * @date 2026-11-04
 */
@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiController {

    private final OrderAssistService orderAssistService;
    private final ServiceChatService serviceChatService;

    /**
     * 发单助手：一句话解析发单信息
     */
    @PostMapping("/order-assist")
    public Result<OrderAssistVO> orderAssist(@Valid @RequestBody OrderAssistDTO orderAssistDTO) {
        return Result.success(orderAssistService.parse(orderAssistDTO));
    }

    /**
     * 智能客服：发送消息
     */
    @PostMapping("/chat")
    public Result<String> chat(@Valid @RequestBody ChatSendDTO chatSendDTO) {
        return Result.success(serviceChatService.chat(chatSendDTO));
    }

    /**
     * 智能客服：历史消息
     */
    @GetMapping("/chat/history")
    public Result<List<ChatMessageVO>> history() {
        return Result.success(serviceChatService.history(StpUtil.getLoginIdAsLong()));
    }

    /**
     * 提交转人工（已有未关闭工单幂等返回）
     */
    @PostMapping("/chat/manual")
    public Result<ManualTicketVO> requestManual() {
        return Result.success(serviceChatService.requestManual(StpUtil.getLoginIdAsLong()));
    }

    /**
     * 我的未关闭工单状态（无则 data 为 null）
     */
    @GetMapping("/chat/manual")
    public Result<ManualTicketVO> myManual() {
        return Result.success(serviceChatService.myManual(StpUtil.getLoginIdAsLong()));
    }
}