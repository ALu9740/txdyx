package com.txdyx.ai.service.impl;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.txdyx.ai.client.DashScopeClient;
import com.txdyx.ai.dto.RiskAlertPageDTO;
import com.txdyx.ai.dto.RiskHandleDTO;
import com.txdyx.ai.entity.SysAiConfig;
import com.txdyx.ai.entity.SysRiskAlert;
import com.txdyx.ai.enums.AiErrorCode;
import com.txdyx.ai.enums.RiskTypeEnum;
import com.txdyx.ai.mapper.AiSupportMapper;
import com.txdyx.ai.mapper.SysRiskAlertMapper;
import com.txdyx.ai.service.AiConfigService;
import com.txdyx.ai.service.RiskDetectService;
import com.txdyx.ai.vo.PairStatVO;
import com.txdyx.ai.vo.RiskAlertVO;
import com.txdyx.ai.vo.RoomCountVO;
import com.txdyx.common.core.PageResult;
import com.txdyx.common.exception.BusinessException;
import cn.dev33.satoken.stp.StpUtil;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 风控异常检测 服务实现
 * 四条规则：批量注册 / 高频取消 / 互接刷单 / 资金闭环（互转环）
 *
 * @author Alu
 * @date 2026-11-04
 */
@Service
@RequiredArgsConstructor
public class RiskDetectServiceImpl implements RiskDetectService {

    private static final Logger log = LoggerFactory.getLogger(RiskDetectServiceImpl.class);

    private static final int REGISTER_DAYS = 7;
    private static final int REGISTER_MIN_COUNT = 5;
    private static final int CANCEL_DAYS = 30;
    private static final int PAIR_DAYS = 30;
    private static final int FAKE_ORDER_MIN_COUNT = 5;
    private static final int WALLET_LOOP_MIN_COUNT = 3;

    private final AiSupportMapper aiSupportMapper;
    private final SysRiskAlertMapper alertMapper;
    private final AiConfigService aiConfigService;
    private final DashScopeClient dashScopeClient;

    /** 每天凌晨 3 点自动扫描 */
    @Scheduled(cron = "0 0 3 * * ?")
    public void scheduledScan() {
        int created = scan();
        log.info("[风控] 定时扫描完成，新增告警 {} 条", created);
    }

    @Override
    public int scan() {
        int created = 0;
        created += scanBatchRegister();
        created += scanHighCancel();
        created += scanFakeOrder();
        created += scanWalletLoop();
        return created;
    }

    /**
     * 规则一：同宿舍近 7 天注册 >= 5 账号 → 批量注册
     *
     * @return 新增告警数
     */
    private int scanBatchRegister() {
        int created = 0;
        for (RoomCountVO row : aiSupportMapper.selectBatchRegisterRooms(REGISTER_DAYS, REGISTER_MIN_COUNT)) {
            Long mainUserId = row.getFirstUserId();
            if (mainUserId == null || alertExistsToday(mainUserId, null, RiskTypeEnum.BATCH_REGISTER)) {
                continue;
            }
            Map<String, Object> metrics = new LinkedHashMap<>();
            metrics.put("dormPath", row.getDormPath());
            metrics.put("count", row.getCnt());
            metrics.put("days", REGISTER_DAYS);
            insertAlert(RiskTypeEnum.BATCH_REGISTER, mainUserId, null,
                    "宿舍「" + row.getDormPath() + "」近 " + REGISTER_DAYS + " 天新注册 " + row.getCnt()
                            + " 个账号，疑似批量注册小号", metrics);
            created++;
        }
        return created;
    }

    /**
     * 规则二：近 30 天发单 >=10 且取消 >=5 且取消率 >=50% → 高频取消
     *
     * @return 新增告警数
     */
    private int scanHighCancel() {
        int created = 0;
        for (PairStatVO row : aiSupportMapper.selectCancelStats(CANCEL_DAYS)) {
            if (row.getUserId() == null || alertExistsToday(row.getUserId(), null, RiskTypeEnum.HIGH_CANCEL)) {
                continue;
            }
            long rate = Math.round(row.getCancelled() * 100.0 / row.getTotal());
            Map<String, Object> metrics = new LinkedHashMap<>();
            metrics.put("total", row.getTotal());
            metrics.put("cancelled", row.getCancelled());
            metrics.put("cancelRate", rate + "%");
            metrics.put("days", CANCEL_DAYS);
            insertAlert(RiskTypeEnum.HIGH_CANCEL, row.getUserId(), null,
                    "用户 " + row.getStudentNo() + "（" + row.getNickname() + "）近 " + CANCEL_DAYS
                            + " 天下单 " + row.getTotal() + " 单、取消 " + row.getCancelled()
                            + " 单（取消率 " + rate + "%），疑似恶意发单", metrics);
            created++;
        }
        return created;
    }

    /**
     * 规则三：同发单人+同骑手近 30 天完成 >= 5 单 → 互接刷单
     *
     * @return 新增告警数
     */
    private int scanFakeOrder() {
        int created = 0;
        for (PairStatVO row : aiSupportMapper.selectCompletePairs(PAIR_DAYS)) {
            if (row.getCnt() < FAKE_ORDER_MIN_COUNT
                    || row.getUserId() == null || row.getRiderId() == null
                    || alertExistsToday(row.getUserId(), row.getRiderId(), RiskTypeEnum.FAKE_ORDER)) {
                continue;
            }
            Map<String, Object> metrics = new LinkedHashMap<>();
            metrics.put("cnt", row.getCnt());
            metrics.put("totalAmount", row.getTotalAmount());
            metrics.put("days", PAIR_DAYS);
            insertAlert(RiskTypeEnum.FAKE_ORDER, row.getUserId(), row.getRiderId(),
                    "用户 " + row.getStudentNo() + "（" + row.getNickname() + "）与骑手 " + row.getRiderStudentNo()
                            + "（" + row.getRiderNickname() + "）近 " + PAIR_DAYS + " 天互完成 " + row.getCnt()
                            + " 单、涉及赏金 " + row.getTotalAmount() + " 元，疑似互接刷单", metrics);
            created++;
        }
        return created;
    }

    /**
     * 规则四：A→B 与 B→A 双向完成均 >=3 单且金额接近（差额<=10%）→ 资金闭环
     *
     * @return 新增告警数
     */
    private int scanWalletLoop() {
        int created = 0;
        List<PairStatVO> pairs = aiSupportMapper.selectCompletePairs(PAIR_DAYS);
        Map<String, PairStatVO> index = new HashMap<>();
        for (PairStatVO p : pairs) {
            if (p.getUserId() != null && p.getRiderId() != null) {
                index.put(p.getUserId() + ":" + p.getRiderId(), p);
            }
        }
        for (PairStatVO p : pairs) {
            if (p.getUserId() == null || p.getRiderId() == null
                    || p.getCnt() < WALLET_LOOP_MIN_COUNT
                    // 只从 ID 小的一侧立 case，避免同一对记两条
                    || p.getUserId() >= p.getRiderId()) {
                continue;
            }
            PairStatVO reverse = index.get(p.getRiderId() + ":" + p.getUserId());
            if (reverse == null || reverse.getCnt() < WALLET_LOOP_MIN_COUNT) {
                continue;
            }
            if (!amountClose(p.getTotalAmount(), reverse.getTotalAmount())) {
                continue;
            }
            if (alertExistsToday(p.getUserId(), p.getRiderId(), RiskTypeEnum.WALLET_LOOP)) {
                continue;
            }
            Map<String, Object> metrics = new LinkedHashMap<>();
            metrics.put("forwardCnt", p.getCnt());
            metrics.put("forwardAmount", p.getTotalAmount());
            metrics.put("reverseCnt", reverse.getCnt());
            metrics.put("reverseAmount", reverse.getTotalAmount());
            metrics.put("days", PAIR_DAYS);
            insertAlert(RiskTypeEnum.WALLET_LOOP, p.getUserId(), p.getRiderId(),
                    "用户 " + p.getStudentNo() + " 与 " + p.getRiderStudentNo() + " 近 " + PAIR_DAYS
                            + " 天双向互完成订单（" + p.getCnt() + " 单/" + p.getTotalAmount() + " 元 与 "
                            + reverse.getCnt() + " 单/" + reverse.getTotalAmount() + " 元），资金闭环且金额接近，疑似互刷套利",
                    metrics);
            created++;
        }
        return created;
    }

    /**
     * 金额接近：差额 <= 10%
     *
     * @param a 金额 a
     * @param b 金额 b
     * @return 是否接近
     */
    private boolean amountClose(BigDecimal a, BigDecimal b) {
        if (a == null) {
            a = BigDecimal.ZERO;
        }
        if (b == null) {
            b = BigDecimal.ZERO;
        }
        BigDecimal max = a.max(b);
        if (max.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }
        return a.subtract(b).abs().multiply(BigDecimal.TEN).compareTo(max) <= 0;
    }

    /**
     * 当天已存在同主体+同关联+同类型且待处理的告警则跳过
     *
     * @param userId 主体 ID
     * @param relatedUserId 关联 ID
     * @param type 告警类型
     * @return 是否存在
     */
    private boolean alertExistsToday(Long userId, Long relatedUserId, RiskTypeEnum type) {
        Long cnt = alertMapper.selectCount(new LambdaQueryWrapper<SysRiskAlert>()
                .eq(SysRiskAlert::getUserId, userId)
                .eq(relatedUserId != null, SysRiskAlert::getRelatedUserId, relatedUserId)
                .isNull(relatedUserId == null, SysRiskAlert::getRelatedUserId)
                .eq(SysRiskAlert::getRiskType, type.name())
                .eq(SysRiskAlert::getStatus, 0)
                .ge(SysRiskAlert::getCreatedAt, LocalDate.now().atStartOfDay()));
        return cnt != null && cnt > 0;
    }

    /**
     * 插入告警
     *
     * @param type 告警类型
     * @param userId 主体用户 ID
     * @param relatedUserId 关联用户 ID
     * @param detail 风险描述
     * @param metrics 指标快照
     */
    private void insertAlert(RiskTypeEnum type, Long userId, Long relatedUserId, String detail, Map<String, Object> metrics) {
        SysRiskAlert alert = new SysRiskAlert();
        alert.setRiskType(type.name());
        alert.setUserId(userId);
        alert.setRelatedUserId(relatedUserId);
        alert.setDetail(detail);
        alert.setMetrics(JSONUtil.toJsonStr(metrics));
        alert.setStatus(0);
        alertMapper.insert(alert);
    }

    @Override
    public PageResult<RiskAlertVO> page(RiskAlertPageDTO riskAlertPageDTO) {
        // 初始化分页参数
        Page<RiskAlertVO> page = new Page<>(riskAlertPageDTO.getPageNum(), riskAlertPageDTO.getPageSize());
        //
        IPage<RiskAlertVO> result = aiSupportMapper.selectRiskPage(page,riskAlertPageDTO.getRiskType(),riskAlertPageDTO.getStatus());
        return PageResult.of(result.getTotal(), result.getCurrent(), result.getSize(), result.getRecords());
    }



    @Override
    public void handle(Long id, RiskHandleDTO riskHandleDTO) {
        // 查询告警
        SysRiskAlert sysRiskAlert = alertMapper.selectById(id);
        if (sysRiskAlert == null) {
            throw new BusinessException(AiErrorCode.RISK_ALERT_NOT_FOUND);
        }
        if (sysRiskAlert.getStatus() != 0) {
            throw new BusinessException(AiErrorCode.RISK_ALERT_ALREADY_HANDLED);
        }
        sysRiskAlert.setStatus(riskHandleDTO.getStatus());
        sysRiskAlert.setHandleRemark(riskHandleDTO.getHandleRemark());
        // 处理人：当前登录用户
        sysRiskAlert.setHandledBy(StpUtil.getLoginIdAsLong());
        sysRiskAlert.setHandledAt(LocalDateTime.now());
        alertMapper.updateById(sysRiskAlert);
    }

    @Override
    public Map<String, String> aiRead(Long id) {
        SysRiskAlert sysRiskAlert = alertMapper.selectById(id);
        if (sysRiskAlert == null) {
            throw new BusinessException(AiErrorCode.RISK_ALERT_NOT_FOUND);
        }
        SysAiConfig config = aiConfigService.getDefaultConfig();
        RiskTypeEnum type = RiskTypeEnum.of(sysRiskAlert.getRiskType());
        String reply = dashScopeClient.chat(config, List.of(
                Map.of("role", "system", "content", """
                        你是校园代取快递平台的风控专家。根据风控告警内容输出处置建议，输出 JSON：
                        {"level":"低|中|高","advice":"80字以内的处置建议，例如先联系核实、限制功能、封号等"}"""),
                Map.of("role", "user", "content",
                        "告警类型：" + (type != null ? type.getText() : sysRiskAlert.getRiskType())
                                + "\n告警内容：" + sysRiskAlert.getDetail()
                                + "\n指标：" + sysRiskAlert.getMetrics())
        ), 0.3, true);
        Map<String, String> result = new LinkedHashMap<>();
        try {
            JSONObject obj = JSONUtil.parseObj(DashScopeClient.extractJson(reply));
            result.put("level", obj.getStr("level", "中"));
            result.put("advice", obj.getStr("advice", ""));
        } catch (Exception e) {
            throw new BusinessException(AiErrorCode.AI_PARSE_FAILED);
        }
        return result;
    }
}