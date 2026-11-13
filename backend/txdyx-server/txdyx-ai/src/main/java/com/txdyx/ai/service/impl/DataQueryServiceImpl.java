package com.txdyx.ai.service.impl;

import cn.hutool.json.JSONUtil;
import com.txdyx.ai.client.DashScopeClient;
import com.txdyx.ai.dto.DataQueryDTO;
import com.txdyx.ai.entity.SysAiConfig;
import com.txdyx.ai.enums.AiErrorCode;
import com.txdyx.ai.service.AiConfigService;
import com.txdyx.ai.service.DataQueryService;
import com.txdyx.ai.vo.DataQueryVO;
import com.txdyx.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.ResultSetMetaData;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * 自然语言查数 服务实现
 *
 * 安全设计：
 * 1. 生成的 SQL 必须是单条 SELECT（去注释 / 去尾分号 / 前缀校验 / 多语句拦截）；
 * 2. 词边界黑名单拦截写操作与文件操作关键字；
 * 3. 未带 LIMIT 的 SQL 包裹为 SELECT * FROM (...) _ai_query LIMIT 100；
 * 4. JdbcTemplate 每次新建，maxRows=101 + queryTimeout=10s 双保险。
 *
 * @author Alu
 * @date 2026-11-04
 */
@Service
@RequiredArgsConstructor
public class DataQueryServiceImpl implements DataQueryService {

    private static final Logger log = LoggerFactory.getLogger(DataQueryServiceImpl.class);

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /** 写操作 / 文件操作 / 多语句关键字（词边界匹配） */
    private static final Pattern FORBIDDEN = Pattern.compile("\\b(insert|update|delete|drop|alter|create|truncate|grant|revoke|merge|replace|call|lock|unlock|into|outfile|infile|load_file|prepare|execute)\\b", Pattern.CASE_INSENSITIVE);

    private static final Pattern HAS_LIMIT = Pattern.compile("\\blimit\\s+\\d+", Pattern.CASE_INSENSITIVE);

    private static final String SCHEMA_PROMPT = """
            你是 MySQL 数据专家。数据库名 txdyx（校园代取快递平台），可用表结构如下（所有表都有 \
            is_deleted 逻辑删除字段，0=未删除，查询必须带 is_deleted=0）：
            1. user 用户表：id, student_no 学号, nickname 昵称, email, gender 性别(0未知1男2女), \
            dorm_room_id 绑定宿舍ID, order_count 累计下单数, role_id 角色ID(NULL=学生), \
            status(0正常1禁用), last_login_time, created_at 注册时间
            2. rider 骑手表：id, user_id, real_name, credit_score 信用分, accept_count 累计接单数, \
            audit_status(0待审核1通过2驳回), status(0正常1禁用), application_time 申请时间
            3. orders 订单表：id, order_no 订单号, user_id 发单人ID, rider_id 骑手ID(接单前NULL), \
            station_id 驿站ID, pickup_code 取件码, express_desc 描述, dorm_room_id 送达宿舍ID, \
            delivery_address 地址快照, bounty 赏金, expect_time 期望送达时间, \
            status(0待支付1待接单2已接单3配送中4已送达5已完成6已取消), pay_time 支付时间, \
            accept_time 接单时间, complete_time 完成时间, cancel_time 取消时间, cancel_reason 取消原因, created_at
            4. station 驿站表：id, name, type(1校内2校外), address, status
            5. wallet 钱包表：id, user_id, balance 余额
            6. wallet_transaction 钱包流水表：id, user_id, order_no, \
            type(RECHARGE充值/PAY支付赏金/REFUND退款/RELEASE释放赏金/WITHDRAW提现), amount(正入负出), \
            balance_before, balance_after, status(SUCCESS/FAIL/PENDING), created_at
            7. dorm_area/dorm_building/dorm_floor/dorm_room 宿舍四级：\
            dorm_room(floor_id, room_num), dorm_floor(building_id, floor_num), \
            dorm_building(area_id, name), dorm_area(name)
            8. sys_role 角色表：id, role_code(super_admin/admin/operator), role_name

            规则：
            - 只能生成一条只读 SELECT 语句；
            - 时间筛选用 CURDATE() / DATE_SUB(NOW(), INTERVAL n DAY) 等函数，不要编造日期字面量；
            - 聚合查询记得 GROUP BY；字符串模糊匹配用 LIKE CONCAT('%','xx','%')；
            - 不要写 LIMIT（系统会自动加）；不要使用分号结尾；
            - 输出 JSON：{"sql":"SELECT ..."}，不要输出任何其它内容。""";

    private final AiConfigService aiConfigService;
    private final DashScopeClient dashScopeClient;
    private final DataSource dataSource;

    @Override
    public DataQueryVO query(DataQueryDTO dataQueryDTO) {
        String question = dataQueryDTO.getQuestion();
        SysAiConfig config = aiConfigService.getDefaultConfig();

        // 1. 生成 SQL
        String reply = dashScopeClient.chat(config, List.of(
                Map.of("role", "system", "content", SCHEMA_PROMPT),
                Map.of("role", "user", "content", "业务问题：" + question)
        ), 0.0, true);
        String sql;
        try {
            sql = JSONUtil.parseObj(DashScopeClient.extractJson(reply)).getStr("sql");
        } catch (Exception e) {
            throw new BusinessException(AiErrorCode.AI_PARSE_FAILED);
        }

        // 2. 安全校验
        String checked = validate(sql);

        // 3. 只读执行（每次新建 JdbcTemplate，maxRows + 超时双保险）
        List<String> columns = new ArrayList<>();
        List<Map<String, Object>> rows = new ArrayList<>();
        try {
            JdbcTemplate jt = new JdbcTemplate(dataSource);
            jt.setMaxRows(101);
            jt.setQueryTimeout(10);
            jt.query(checked, rs -> {
                try {
                    ResultSetMetaData md = rs.getMetaData();
                    if (columns.isEmpty()) {
                        for (int i = 1; i <= md.getColumnCount(); i++) {
                            columns.add(md.getColumnLabel(i));
                        }
                    }
                    Map<String, Object> row = new LinkedHashMap<>();
                    for (int i = 1; i <= md.getColumnCount(); i++) {
                        row.put(md.getColumnLabel(i), normalizeValue(rs.getObject(i)));
                    }
                    rows.add(row);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            });
        } catch (Exception e) {
            log.warn("[问数] SQL 执行失败: {} | {}", checked, e.getMessage());
            throw new BusinessException(AiErrorCode.SQL_EXECUTE_FAILED);
        }

        // 4. LLM 总结（最多喂 30 行，防止 token 超限）
        String summary = summarize(config, question, checked, rows);

        DataQueryVO vo = new DataQueryVO();
        vo.setQuestion(question);
        vo.setSql(checked);
        vo.setColumns(columns);
        vo.setRows(rows);
        vo.setSummary(summary);
        return vo;
    }

    /** SQL 白名单校验：注释剥离 / 单条 / SELECT 前缀 / 关键字黑名单 / LIMIT 包裹 */
    private String validate(String sql) {
        if (!StringUtils.hasText(sql)) {
            throw new BusinessException(AiErrorCode.AI_PARSE_FAILED);
        }
        // 剥注释
        String s = sql.replaceAll("--[^\\n]*", " ").replaceAll("/\\*[\\s\\S]*?\\*/", " ").trim();
        // 去尾分号
        if (s.endsWith(";")) {
            s = s.substring(0, s.length() - 1).trim();
        }
        if (s.contains(";")) {
            throw new BusinessException(AiErrorCode.SQL_NOT_SELECT);
        }
        if (!s.toLowerCase(Locale.ROOT).startsWith("select")) {
            throw new BusinessException(AiErrorCode.SQL_NOT_SELECT);
        }
        if (FORBIDDEN.matcher(s).find()) {
            throw new BusinessException(AiErrorCode.SQL_FORBIDDEN_KEYWORD);
        }
        // 已有 LIMIT 则原样执行（已过白名单），否则包裹一层
        if (HAS_LIMIT.matcher(s).find()) {
            return s;
        }
        return "SELECT * FROM ( " + s + " ) _ai_query LIMIT 100";
    }

    /** LLM 总结查询结果 */
    private String summarize(SysAiConfig config, String question, String sql, List<Map<String, Object>> rows) {
        try {
            String dataJson = JSONUtil.toJsonStr(rows.subList(0, Math.min(30, rows.size())));
            return dashScopeClient.chat(config, List.of(
                    Map.of("role", "system", "content",
                            "你是数据分析助手。根据业务问题和查询结果用简洁中文回答：先直接给结论，再给 1-2 条运营洞察。不要提及 SQL、表名等技术细节。"),
                    Map.of("role", "user", "content",
                            "业务问题：" + question + "\n查询结果（JSON 数组，最多展示前 30 行，共 "
                                    + rows.size() + " 行）：" + dataJson)
            ), 0.3, false);
        } catch (Exception e) {
            // 总结失败不影响数据返回
            log.warn("[问数] 总结生成失败: {}", e.getMessage());
            return "查询成功，共返回 " + rows.size() + " 行数据。";
        }
    }

    /** 值规整：时间转字符串，其它保持 */
    private Object normalizeValue(Object v) {
        if (v == null) {
            return null;
        }
        if (v instanceof Timestamp ts) {
            return ts.toLocalDateTime().format(TIME_FMT);
        }
        if (v instanceof LocalDateTime dt) {
            return dt.format(TIME_FMT);
        }
        if (v instanceof java.sql.Date d) {
            return d.toString();
        }
        if (v instanceof BigDecimal bd) {
            return bd;
        }
        return v.toString();
    }
}