package com.txdyx.common.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.txdyx.common.constant.SysConfigConstants;
import com.txdyx.common.entity.SysConfig;
import com.txdyx.common.mapper.SysConfigMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 系统配置 服务：sys_config 表 key-value 读写
 * 表内无对应行时返回 null，由调用方决定回退默认值
 *
 * @author Alu
 * @date 2026-12-02
 */
@Service
@RequiredArgsConstructor
public class SysConfigService {

    private final SysConfigMapper sysConfigMapper;

    /**
     * 读配置，未配置返回 null
     */
    public String get(String key) {
        SysConfig config = sysConfigMapper.selectOne(
                new LambdaQueryWrapper<SysConfig>().eq(SysConfig::getConfigKey, key));
        return config == null ? null : config.getConfigValue();
    }

    /**
     * 读配置，未配置返回默认值
     */
    public String getOrDefault(String key, String defaultValue) {
        String value = get(key);
        return StringUtils.hasText(value) ? value : defaultValue;
    }

    /**
     * 写配置（存在则更新，不存在则插入）
     */
    public void put(String key, String value, String remark) {
        SysConfig existing = sysConfigMapper.selectOne(
                new LambdaQueryWrapper<SysConfig>().eq(SysConfig::getConfigKey, key));
        if (existing == null) {
            SysConfig config = new SysConfig();
            config.setConfigKey(key);
            config.setConfigValue(value);
            config.setRemark(remark);
            sysConfigMapper.insert(config);
        } else {
            existing.setConfigValue(value);
            if (remark != null) {
                existing.setRemark(remark);
            }
            sysConfigMapper.updateById(existing);
        }
    }

    /**
     * 当前验证码类型（只允许三种合法值，非法/未配置回退默认文字点选）
     */
    public String getCaptchaType() {
        String value = get(SysConfigConstants.KEY_CAPTCHA_TYPE);
        return SysConfigConstants.CAPTCHA_TYPES.contains(value)
                ? value : SysConfigConstants.DEFAULT_CAPTCHA_TYPE;
    }
}
