package com.txdyx.ai.service.impl;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.txdyx.ai.client.DashScopeClient;
import com.txdyx.ai.dto.OrderAssistDTO;
import com.txdyx.ai.entity.SysAiConfig;
import com.txdyx.ai.enums.AiErrorCode;
import com.txdyx.ai.mapper.AiSupportMapper;
import com.txdyx.ai.service.AiConfigService;
import com.txdyx.ai.service.OrderAssistService;
import com.txdyx.ai.vo.DormOptionVO;
import com.txdyx.ai.vo.OrderAssistVO;
import com.txdyx.ai.vo.StationBriefVO;
import com.txdyx.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 发单助手 服务实现
 *
 * @author Alu
 * @date 2026-11-04
 */
@Service
@RequiredArgsConstructor
public class OrderAssistServiceImpl implements OrderAssistService {

    private static final String SYSTEM_PROMPT = """
            你是校园代取快递平台"同学带一下"的发单信息抽取助手。用户会用一句话描述发单需求，\
            你需要抽取以下字段并输出 JSON（不要输出任何其它内容）：
            {
              "stationName": "取件驿站名，尽量从提供的驿站列表里选，匹配不上就填空串",
              "pickupCode": "快递取件码，如 3-2-1024",
              "expressDesc": "快递描述（大小/重量/类型），没有就填空串",
              "dormArea": "宿舍区名，如 八区",
              "dormBuilding": "楼栋名，如 1栋",
              "dormFloor": "楼层，纯数字字符串，如 3",
              "dormRoom": "宿舍房间号，如 101",
              "bounty": 赏金数字（元），没提到填 null,
              "timeDesc": "期望送达时间的原文描述，如 今天下午5点前 / 尽快 / 明天中午，没提到填空串"
            }
            规则：只抽取用户明确表达的意图，不要编造；金额只填数字。""";

    private final AiConfigService aiConfigService;
    private final DashScopeClient dashScopeClient;
    private final AiSupportMapper aiSupportMapper;

    @Override
    public OrderAssistVO parse(OrderAssistDTO orderAssistDTO) {
        // 获取默认配置
        SysAiConfig config = aiConfigService.getDefaultConfig();
        // 用户输入
        String text = orderAssistDTO.getText();
        // 系统实时数据：驿站 + 宿舍区，作为候选喂给模型
        List<StationBriefVO> stations = aiSupportMapper.selectStationOptions();
        List<DormOptionVO> dorms = aiSupportMapper.selectDormOptions();
        StringBuilder candidates = new StringBuilder();
        candidates.append("驿站列表：");
        for (StationBriefVO s : stations) {
            candidates.append(s.getName()).append("；");
        }
        candidates.append("\n宿舍区列表：");
        dorms.stream().map(DormOptionVO::getAreaName).distinct().forEach(n -> candidates.append(n).append("；"));

        String reply = dashScopeClient.chat(config, List.of(
                Map.of("role", "system", "content", SYSTEM_PROMPT),
                Map.of("role", "user", "content", candidates + "\n用户输入：" + text)
        ), 0.1, true);

        JSONObject obj;
        try {
            obj = JSONUtil.parseObj(DashScopeClient.extractJson(reply));
        } catch (Exception e) {
            throw new BusinessException(AiErrorCode.AI_PARSE_FAILED);
        }

        OrderAssistVO vo = new OrderAssistVO();
        List<String> filled = new ArrayList<>();

        // 驿站对齐
        String stationName = obj.getStr("stationName", "");
        StationBriefVO station = matchStation(stations, stationName);
        if (station != null) {
            vo.setStationId(station.getId());
            vo.setStationName(station.getName());
            filled.add("stationName");
        }
        // 取件码 / 描述
        String pickupCode = obj.getStr("pickupCode", "");
        if (StringUtils.hasText(pickupCode)) {
            vo.setPickupCode(pickupCode);
            filled.add("pickupCode");
        }
        String expressDesc = obj.getStr("expressDesc", "");
        if (StringUtils.hasText(expressDesc)) {
            vo.setExpressDesc(expressDesc);
            filled.add("expressDesc");
        }
        // 宿舍四级对齐（逐级 contains，失败即停）
        matchDorm(dorms, obj.getStr("dormArea", ""), obj.getStr("dormBuilding", ""),
                obj.getStr("dormFloor", ""), obj.getStr("dormRoom", ""), vo, filled);
        // 赏金
        BigDecimal bounty = obj.getBigDecimal("bounty");
        if (bounty != null && bounty.compareTo(BigDecimal.ZERO) > 0) {
            vo.setBounty(bounty);
            filled.add("bounty");
        }
        // 时间描述（原文回显，由用户在表单里确认）
        String timeDesc = obj.getStr("timeDesc", "");
        if (StringUtils.hasText(timeDesc)) {
            vo.setTimeDesc(timeDesc);
        }
        vo.setFilled(filled);
        return vo;
    }

    /**
     * 驿站匹配：候选里名称互相包含即命中
     */
    private StationBriefVO matchStation(List<StationBriefVO> stations, String input) {
        if (!StringUtils.hasText(input)) {
            return null;
        }
        String n = input.trim();
        for (StationBriefVO s : stations) {
            if (s.getName().contains(n) || n.contains(s.getName())) {
                return s;
            }
        }
        return null;
    }

    /**
     * 宿舍四级匹配：区 → 楼栋 → 楼层 → 宿舍，逐级 contains，断链即停止
     */
    private void matchDorm(List<DormOptionVO> dorms, String areaName, String buildingName,
                           String floorStr, String roomStr, OrderAssistVO vo, List<String> filled) {
        if (dorms.isEmpty() || !StringUtils.hasText(areaName)) {
            return;
        }
        List<DormOptionVO> candidates = dorms;
        // 区
        String a = areaName.trim();
        List<DormOptionVO> matched = candidates.stream()
                .filter(d -> d.getAreaName() != null && (d.getAreaName().contains(a) || a.contains(d.getAreaName())))
                .toList();
        if (matched.isEmpty()) {
            return;
        }
        candidates = matched;
        vo.setAreaId(candidates.get(0).getAreaId());
        vo.setAreaName(candidates.get(0).getAreaName());
        filled.add("areaName");
        // 楼栋
        if (StringUtils.hasText(buildingName)) {
            String b = buildingName.trim();
            List<DormOptionVO> bm = candidates.stream()
                    .filter(d -> d.getBuildingName() != null
                            && (d.getBuildingName().contains(b) || b.contains(d.getBuildingName())))
                    .toList();
            if (bm.isEmpty()) {
                return;
            }
            candidates = bm;
            vo.setBuildingId(candidates.get(0).getBuildingId());
            vo.setBuildingName(candidates.get(0).getBuildingName());
            filled.add("buildingName");
        } else {
            return;
        }
        // 楼层（数字比较）
        Integer floorNum = parseFloor(floorStr);
        if (floorNum != null) {
            List<DormOptionVO> fm = candidates.stream()
                    .filter(d -> Objects.equals(d.getFloorNum(), floorNum))
                    .toList();
            if (fm.isEmpty()) {
                return;
            }
            candidates = fm;
            vo.setFloorId(candidates.get(0).getFloorId());
            vo.setFloorNum(candidates.get(0).getFloorNum());
            filled.add("floorNum");
        } else {
            return;
        }
        // 房间
        if (StringUtils.hasText(roomStr)) {
            String r = roomStr.trim();
            List<DormOptionVO> rm = candidates.stream()
                    .filter(d -> d.getRoomNum() != null && (d.getRoomNum().contains(r) || r.contains(d.getRoomNum())))
                    .toList();
            if (rm.isEmpty()) {
                return;
            }
            DormOptionVO hit = rm.get(0);
            vo.setRoomId(hit.getRoomId());
            vo.setRoomNum(hit.getRoomNum());
            filled.add("roomNum");
        }
    }

    /**
     * 从 "3" / "3层" / "三楼" 里提楼层数字
     */
    private Integer parseFloor(String floorStr) {
        if (!StringUtils.hasText(floorStr)) {
            return null;
        }
        String digits = floorStr.replaceAll("[^0-9]", "");
        if (digits.isEmpty()) {
            return null;
        }
        try {
            return Integer.parseInt(digits);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}