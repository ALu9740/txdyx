package com.txdyx.ai.enums;

import com.txdyx.common.core.IErrorCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * AI 模块 状态码
 *
 * @author Alu
 * @date 2026-11-04
 */
@Getter
@AllArgsConstructor
public enum AiErrorCode implements IErrorCode {
    AI_CONFIG_NOT_FOUND(8001, "未找到可用的 AI 模型配置，请联系管理员"),
    AI_CONFIG_KEY_EMPTY(8002, "该模型未配置 API Key，请先在管理后台填写"),
    AI_CONFIG_NAME_EXISTS(8003, "该模型标识已存在"),
    AI_CALL_FAILED(8004, "AI 服务调用失败，请稍后再试"),
    AI_PARSE_FAILED(8005, "AI 返回结果解析失败，请重试"),
    SQL_NOT_SELECT(8006, "仅支持只读 SELECT 查询"),
    SQL_FORBIDDEN_KEYWORD(8007, "生成的 SQL 含有禁止的关键字"),
    SQL_EXECUTE_FAILED(8008, "SQL 执行失败"),
    RISK_ALERT_NOT_FOUND(8009, "风险告警不存在"),
    RISK_ALERT_ALREADY_HANDLED(8010, "该告警已处理，请刷新列表"),
    MANUAL_TICKET_NOT_FOUND(8011, "工单不存在"),
    MANUAL_TICKET_EXISTS(8012, "已有进行中的人工工单，请勿重复提交"),
    MANUAL_TICKET_CLOSED(8013, "工单已关闭，无法继续回复"),
    ;

    private final Integer code;
    private final String message;
}
