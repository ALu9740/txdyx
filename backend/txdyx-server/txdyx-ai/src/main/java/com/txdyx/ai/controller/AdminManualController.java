package com.txdyx.ai.controller;

import com.txdyx.ai.dto.AdminManualPageDTO;
import com.txdyx.ai.dto.ManualReplyDTO;
import com.txdyx.ai.service.ManualServiceService;
import com.txdyx.ai.vo.ChatMessageVO;
import com.txdyx.ai.vo.ManualTicketVO;
import com.txdyx.common.annotation.OperLog;
import com.txdyx.common.core.PageResult;
import com.txdyx.common.core.Result;
import com.txdyx.common.enums.OperType;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * B 端人工客服工单 控制器
 *
 * @author Alu
 * @date 2026-11-06
 */
@RestController
@RequestMapping("/api/admin/ai/manual")
@RequiredArgsConstructor
public class AdminManualController {

    private final ManualServiceService manualServiceService;

    /**
     * 工单分页（status：0待介入 1处理中 2已关闭，不传查全部）
     */
    @GetMapping("/page")
    public Result<PageResult<ManualTicketVO>> page(@Valid AdminManualPageDTO adminManualPageDTO) {
        return Result.success(manualServiceService.page(adminManualPageDTO));
    }

    /**
     * 工单用户最近 50 条对话（时间正序）
     */
    @GetMapping("/{id}/messages")
    public Result<List<ChatMessageVO>> messages(@PathVariable Long id) {
        return Result.success(manualServiceService.messages(id));
    }

    /**
     * 管理员回复
     */
    @OperLog(module = "客服工单", type = OperType.OTHER, desc = "回复客服工单")
    @PostMapping("/{id}/reply")
    public Result<Void> reply(@PathVariable Long id, @Valid @RequestBody ManualReplyDTO manualReplyDTO) {
        manualServiceService.reply(id, manualReplyDTO.getContent());
        return Result.success();
    }

    /**
     * 关闭工单
     */
    @OperLog(module = "客服工单", type = OperType.STATUS, desc = "关闭客服工单")
    @PutMapping("/{id}/close")
    public Result<Void> close(@PathVariable Long id) {
        manualServiceService.close(id);
        return Result.success();
    }
}