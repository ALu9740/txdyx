package com.txdyx.ai.service;

import com.txdyx.ai.dto.DataQueryDTO;
import com.txdyx.ai.vo.DataQueryVO;

/**
 * 自然语言查数 服务
 *
 * @author Alu
 * @date 2026-11-04
 */
public interface DataQueryService {

    /**
     * 问数：生成 SQL → 安全校验 → 只读执行 → LLM 总结
     *
     * @param dataQueryDTO 问题 DTO
     * @return 查询结果
     */
    DataQueryVO query(DataQueryDTO dataQueryDTO);
}