package com.txdyx.ai.client;

import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.txdyx.ai.entity.SysAiConfig;
import com.txdyx.ai.enums.AiErrorCode;
import com.txdyx.common.exception.BusinessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 阿里云百炼 DashScope 客户端（OpenAI 兼容模式）
 *
 * @author Alu
 * @date 2026-11-04
 */
@Component
public class DashScopeClient {

    private static final Logger log = LoggerFactory.getLogger(DashScopeClient.class);

    private final RestClient restClient;

    public DashScopeClient() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5_000);
        factory.setReadTimeout(60_000);
        this.restClient = RestClient.builder().requestFactory(factory).build();
    }

    /**
     * 发起一次对话补全，返回首条回复文本
     *
     * @param config      模型配置（含 baseUrl / apiKey / modelName）
     * @param messages    消息列表，元素形如 {"role":"system|user|assistant","content":"..."}
     * @param temperature 温度，null 则不传（用模型默认）
     * @param jsonMode    true 时要求模型输出 JSON 对象（百炼兼容模式 response_format）
     */
    public String chat(SysAiConfig config, List<Map<String, String>> messages, Double temperature, boolean jsonMode) {
        if (config == null) {
            throw new BusinessException(AiErrorCode.AI_CONFIG_NOT_FOUND);
        }
        if (!StringUtils.hasText(config.getApiKey())) {
            throw new BusinessException(AiErrorCode.AI_CONFIG_KEY_EMPTY);
        }
        Map<String, Object> body = new HashMap<>();
        body.put("model", config.getModelName());
        body.put("messages", messages);
        if (temperature != null) {
            body.put("temperature", temperature);
        }
        if (jsonMode) {
            body.put("response_format", Map.of("type", "json_object"));
        }
        try {
            String resp = restClient.post()
                    .uri(config.getBaseUrl() + "/chat/completions")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + config.getApiKey())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(String.class);
            JSONObject json = JSONUtil.parseObj(resp);
            JSONArray choices = json.getJSONArray("choices");
            if (choices == null || choices.isEmpty()) {
                log.warn("DashScope 返回无 choices: {}", resp);
                throw new BusinessException(AiErrorCode.AI_CALL_FAILED);
            }
            return choices.getJSONObject(0).getJSONObject("message").getStr("content");
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("DashScope 调用失败: model={}", config.getModelName(), e);
            throw new BusinessException(AiErrorCode.AI_CALL_FAILED);
        }
    }

    /**
     * 从模型回复中提取 JSON 对象文本（剥掉 ```json 代码块围栏 / 前后闲话）
     */
    public static String extractJson(String content) {
        if (content == null) {
            return null;
        }
        String s = content.trim();
        int fence = s.indexOf("```");
        if (fence >= 0) {
            int start = s.indexOf('\n', fence);
            int end = s.lastIndexOf("```");
            if (start >= 0 && end > start) {
                s = s.substring(start + 1, end).trim();
            }
        }
        int l = s.indexOf('{');
        int r = s.lastIndexOf('}');
        if (l >= 0 && r > l) {
            return s.substring(l, r + 1);
        }
        return s;
    }
}