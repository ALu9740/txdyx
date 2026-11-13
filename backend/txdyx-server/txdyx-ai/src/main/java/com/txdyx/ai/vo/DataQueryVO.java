package com.txdyx.ai.vo;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 自然语言查数结果
 *
 * @author Alu
 * @date 2026-11-04
 */
@Data
public class DataQueryVO {

    /**
     * 原始问题
     */
    private String question;

    /**
     * 执行的 SQL 语句
     */
    private String sql;

    /**
     * 结果集列名
     */
    private List<String> columns;

    /**
     * 最多 100 行
     */
    private List<Map<String, Object>> rows;

    /**
     * LLM 生成的中文总结
     */
    private String summary;
}