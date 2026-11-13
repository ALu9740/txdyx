package com.txdyx.ai.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.txdyx.ai.entity.AiChatMessage;
import org.apache.ibatis.annotations.Mapper;

/**
 * AI 对话记录 Mapper
 *
 * @author Alu
 * @date 2026-11-04
 */
@Mapper
public interface AiChatMessageMapper extends BaseMapper<AiChatMessage> {
}