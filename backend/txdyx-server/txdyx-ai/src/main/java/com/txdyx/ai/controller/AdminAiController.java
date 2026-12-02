package com.txdyx.ai.controller;

import com.txdyx.ai.dto.DataQueryDTO;
import com.txdyx.ai.dto.RiskAlertPageDTO;
import com.txdyx.ai.dto.RiskHandleDTO;
import com.txdyx.ai.service.DataQueryService;
import com.txdyx.ai.service.RiskDetectService;
import com.txdyx.ai.vo.DataQueryVO;
import com.txdyx.ai.vo.RiskAlertVO;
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

import java.util.Map;

/**
 * B 端 AI 控制器：风控异常检测 / 自然语言查数
 *
 * @author Alu
 * @date 2026-11-04
 */
@RestController
@RequestMapping("/api/admin/ai")
@RequiredArgsConstructor
public class AdminAiController {

    private final RiskDetectService riskDetectService;
    private final DataQueryService dataQueryService;

    /**
     * 立即扫描风控规则
     */
    @OperLog(module = "风险告警", type = OperType.OTHER, desc = "立即扫描风控规则")
    @PostMapping("/risk/scan")
    public Result<Integer> scan() {
        return Result.success("扫描完成，新增 " + riskDetectService.scan() + " 条告警", null);
    }

    /**
     * 风险告警分页
     */
    @GetMapping("/risk/page")
    public Result<PageResult<RiskAlertVO>> page(@Valid RiskAlertPageDTO riskAlertPageDTO) {
        return Result.success(riskDetectService.page(riskAlertPageDTO));
    }


    /**
     * 处理告警：1忽略 2处置
     */
    @OperLog(module = "风险告警", type = OperType.AUDIT, desc = "处理风控告警")
    @PutMapping("/risk/{id}/handle")
    public Result<Void> handle(@PathVariable Long id, @Valid @RequestBody RiskHandleDTO riskHandleDTO) {
        riskDetectService.handle(id, riskHandleDTO);
        return Result.success();
    }

    /**
     * AI 解读单条告警
     */
    @GetMapping("/risk/{id}/ai-read")
    public Result<Map<String, String>> aiRead(@PathVariable Long id) {
        return Result.success(riskDetectService.aiRead(id));
    }

    /**
     * 自然语言查数
     */
    @PostMapping("/data-query")
    public Result<DataQueryVO> dataQuery(@Valid @RequestBody DataQueryDTO dataQueryDTO) {
        return Result.success(dataQueryService.query(dataQueryDTO));
    }
}