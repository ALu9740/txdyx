package com.txdyx.ai.controller;

import com.txdyx.ai.dto.AdminAiConfigPageDTO;
import com.txdyx.ai.dto.AiConfigSaveDTO;
import com.txdyx.ai.dto.AiConfigStatusUpdateDTO;
import com.txdyx.ai.service.AiConfigService;
import com.txdyx.ai.vo.AiConfigVO;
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

/**
 * AI 模型配置 控制器
 *
 * @author Alu
 * @date 2026-11-04
 */
@RestController
@RequestMapping("/api/admin/sys/ai/config")
@RequiredArgsConstructor
public class AdminAiConfigController {

    private final AiConfigService aiConfigService;

    /**
     * 配置分页
     */
    @GetMapping("/page")
    public Result<PageResult<AiConfigVO>> page(@Valid AdminAiConfigPageDTO adminAiConfigPageDTO) {
        return Result.success(aiConfigService.page(adminAiConfigPageDTO));
    }

    /**
     * 新增 / 编辑
     */
    @OperLog(module = "AI模型配置", type = OperType.UPDATE, desc = "保存模型配置")
    @PostMapping
    public Result<Void> save(@Valid @RequestBody AiConfigSaveDTO aiConfigSaveDTO) {
        aiConfigService.save(aiConfigSaveDTO);
        return Result.success();
    }

    /**
     * 启用 / 停用
     */
    @OperLog(module = "AI模型配置", type = OperType.STATUS, desc = "启用/停用模型配置")
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @Valid @RequestBody AiConfigStatusUpdateDTO aiConfigStatusUpdateDTO) {
        aiConfigService.updateStatus(id, aiConfigStatusUpdateDTO);
        return Result.success();
    }

    /**
     * 设为默认模型
     */
    @OperLog(module = "AI模型配置", type = OperType.STATUS, desc = "设为默认模型")
    @PutMapping("/{id}/default")
    public Result<Void> setDefault(@PathVariable Long id) {
        aiConfigService.setDefault(id);
        return Result.success();
    }

    /**
     * 测试连通性
     */
    @PostMapping("/{id}/test")
    public Result<String> test(@PathVariable Long id) {
        return Result.success(aiConfigService.test(id));
    }
}