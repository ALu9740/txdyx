package com.txdyx.ai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.txdyx.ai.client.DashScopeClient;
import com.txdyx.ai.dto.AdminAiConfigPageDTO;
import com.txdyx.ai.dto.AiConfigSaveDTO;
import com.txdyx.ai.dto.AiConfigStatusUpdateDTO;
import com.txdyx.ai.entity.SysAiConfig;
import com.txdyx.ai.enums.AiErrorCode;
import com.txdyx.ai.enums.SysAiConfigIsDefaultEnum;
import com.txdyx.ai.enums.SysAiConfigStatusEnum;
import com.txdyx.ai.mapper.SysAiConfigMapper;
import com.txdyx.ai.service.AiConfigService;
import com.txdyx.ai.vo.AiConfigVO;
import com.txdyx.common.constant.CacheConstants;
import com.txdyx.common.core.PageResult;
import com.txdyx.common.exception.BusinessException;
import com.txdyx.common.util.CacheService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;

/**
 * AI 模型配置 服务实现
 *
 * @author Alu
 * @date 2026-11-04
 */
@Service
@RequiredArgsConstructor
public class AiConfigServiceImpl implements AiConfigService {

    private final SysAiConfigMapper sysAiConfigMapper;
    private final DashScopeClient dashScopeClient;

    private final CacheService cacheService;


    @Override
    public PageResult<AiConfigVO> page(AdminAiConfigPageDTO adminAiConfigPageDTO) {
        //初始化分页参数
        Page<SysAiConfig> page = new Page<>(adminAiConfigPageDTO.getPageNum(), adminAiConfigPageDTO.getPageSize());
        // 构建查询条件
        LambdaQueryWrapper<SysAiConfig> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(adminAiConfigPageDTO.getKeyword())) {
            wrapper.and(w -> w.like(SysAiConfig::getModelName, adminAiConfigPageDTO.getKeyword())
                    .or().like(SysAiConfig::getDisplayName, adminAiConfigPageDTO.getKeyword()));
        }
        // 排序 默认模型优先 按 ID 升序
        wrapper.orderByDesc(SysAiConfig::getIsDefault).orderByAsc(SysAiConfig::getId);
        IPage<SysAiConfig> result = sysAiConfigMapper.selectPage(page, wrapper);
        List<AiConfigVO> vos = result.getRecords().stream().map(this::toVO).toList();
        return PageResult.of(result.getTotal(), result.getCurrent(), result.getSize(), vos);
    }

    @Override
    public void save(AiConfigSaveDTO aiConfigSaveDTO) {
        // 模型标识唯一校验
        Long dup = sysAiConfigMapper.selectCount(new LambdaQueryWrapper<SysAiConfig>()
                .eq(SysAiConfig::getModelName, aiConfigSaveDTO.getModelName())
                .ne(aiConfigSaveDTO.getId() != null, SysAiConfig::getId, aiConfigSaveDTO.getId()));
        if (dup > 0) {
            throw new BusinessException(AiErrorCode.AI_CONFIG_NAME_EXISTS);
        }
        // id 为空 = 新增模型
        if (aiConfigSaveDTO.getId() == null) {
            SysAiConfig config = new SysAiConfig();
            BeanUtils.copyProperties(aiConfigSaveDTO, config);
            config.setId(null);
            config.setStatus(SysAiConfigStatusEnum.ENABLE.getCode());
            config.setIsDefault(SysAiConfigIsDefaultEnum.NO.getCode());
            config.setBaseUrl(aiConfigSaveDTO.getBaseUrl());
            sysAiConfigMapper.insert(config);
            return;
        }
        // id 不为空 = 编辑模型
        SysAiConfig exist = sysAiConfigMapper.selectById(aiConfigSaveDTO.getId());
        if (exist == null) {
            throw new BusinessException(AiErrorCode.AI_CONFIG_NOT_FOUND);
        }
        exist.setModelName(aiConfigSaveDTO.getModelName());
        exist.setDisplayName(aiConfigSaveDTO.getDisplayName());
        exist.setBaseUrl(aiConfigSaveDTO.getBaseUrl());
        exist.setRemark(aiConfigSaveDTO.getRemark());
        // 编辑时 Key 留空 = 保持原 Key
        if (StringUtils.hasText(aiConfigSaveDTO.getApiKey())) {
            exist.setApiKey(aiConfigSaveDTO.getApiKey());
        }
        sysAiConfigMapper.updateById(exist);
        // 缓存失效
        cacheService.evict(CacheConstants.AI_DEFAULT_CONFIG);
    }

    @Override
    public void updateStatus(Long id, AiConfigStatusUpdateDTO aiConfigStatusUpdateDTO) {
        // 获取当前模型配置
        SysAiConfig sysAiConfig = sysAiConfigMapper.selectById(id);
        // 校验模型配置是否存在
        if (sysAiConfig == null) {
            throw new BusinessException(AiErrorCode.AI_CONFIG_NOT_FOUND);
        }
        // 更新状态
        sysAiConfig.setStatus(aiConfigStatusUpdateDTO.getStatus());
        sysAiConfigMapper.updateById(sysAiConfig);
        // 缓存失效
        cacheService.evict(CacheConstants.AI_DEFAULT_CONFIG);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setDefault(Long id) {
        // 获取当前模型配置
        SysAiConfig sysAiConfig = sysAiConfigMapper.selectById(id);
        // 校验模型配置是否存在
        if (sysAiConfig == null) {
            throw new BusinessException(AiErrorCode.AI_CONFIG_NOT_FOUND);
        }
        // 先清空所有默认，再置当前
        SysAiConfig clear = new SysAiConfig();
        clear.setIsDefault(SysAiConfigIsDefaultEnum.NO.getCode());
        sysAiConfigMapper.update(clear, new LambdaQueryWrapper<SysAiConfig>().eq(SysAiConfig::getIsDefault, SysAiConfigIsDefaultEnum.YES.getCode()));
        sysAiConfig.setIsDefault(SysAiConfigIsDefaultEnum.YES.getCode());
        sysAiConfig.setStatus(SysAiConfigStatusEnum.ENABLE.getCode());
        sysAiConfigMapper.updateById(sysAiConfig);
        // 缓存失效
        cacheService.evict(CacheConstants.AI_DEFAULT_CONFIG);
    }

    @Override
    public String test(Long id) {
        // 获取当前模型配置
        SysAiConfig exist = sysAiConfigMapper.selectById(id);
        if (exist == null) {
            throw new BusinessException(AiErrorCode.AI_CONFIG_NOT_FOUND);
        }
        // 测试连通性
        long start = System.currentTimeMillis();
        String reply = dashScopeClient.chat(exist, List.of(
                Map.of("role", "user", "content", "你好，请回复：连接正常")
        ), 0.1, false);
        long cost = System.currentTimeMillis() - start;
        String preview = reply == null ? "" : reply.replaceAll("\\s+", " ");
        if (preview.length() > 30) {
            preview = preview.substring(0, 30) + "...";
        }
        String result = "连通成功，耗时 " + cost + "ms，模型回复：" + preview;
        return result;
    }

    @Override
    public SysAiConfig getDefaultConfig() {
        return cacheService.getOrLoad(CacheConstants.AI_DEFAULT_CONFIG, CacheConstants.AI_TTL, () -> {
            SysAiConfig config = sysAiConfigMapper.selectOne(new LambdaQueryWrapper<SysAiConfig>()
                    .eq(SysAiConfig::getIsDefault, 1)
                    .eq(SysAiConfig::getStatus, 0)
                    .last("LIMIT 1"));
            if (config == null) {
                // 兜底：任意启用中的第一条
                config = sysAiConfigMapper.selectOne(new LambdaQueryWrapper<SysAiConfig>()
                        .eq(SysAiConfig::getStatus, 0)
                        .orderByAsc(SysAiConfig::getId)
                        .last("LIMIT 1"));
            }
            if (config == null) {
                throw new BusinessException(AiErrorCode.AI_CONFIG_NOT_FOUND);
            }
            return config;
        });
    }


    private AiConfigVO toVO(SysAiConfig config) {
        AiConfigVO vo = new AiConfigVO();
        BeanUtils.copyProperties(config, vo);
        // API Key 脱敏：显示前 4 位和尾 4 位
        String key = config.getApiKey();
        if (StringUtils.hasText(key)) {
            vo.setApiKeyMask(key.substring(0, 4) + "****" + key.substring(key.length() - 4, key.length()));
        } else {
            vo.setApiKeyMask("");
        }
        return vo;
    }
}