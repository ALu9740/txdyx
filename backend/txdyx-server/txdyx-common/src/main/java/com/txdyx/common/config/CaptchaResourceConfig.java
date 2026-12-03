package com.txdyx.common.config;

import cloud.tianai.captcha.common.constant.CaptchaTypeConstant;
import cloud.tianai.captcha.common.constant.CommonConstant;
import cloud.tianai.captcha.resource.ResourceStore;
import cloud.tianai.captcha.resource.common.model.dto.Resource;
import cloud.tianai.captcha.resource.impl.LocalMemoryResourceStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * TIANAI-CAPTCHA 资源配置
 *
 * @author Alu
 * @date 2026-10-12
 */
@Configuration
public class CaptchaResourceConfig {

    @Bean
    public ResourceStore resourceStore() {
        LocalMemoryResourceStore resourceStore = new LocalMemoryResourceStore();
        // WORD_IMAGE_CLICK 文字点选 / SLIDER 滑块 / ROTATE 旋转（B端系统配置可切换，资源必须都注册齐）
        List<String> types = List.of(CaptchaTypeConstant.WORD_IMAGE_CLICK,
                CaptchaTypeConstant.SLIDER, CaptchaTypeConstant.ROTATE);
        for (String type : types) {
            for (int i = 1; i <= 4; i++) {
                resourceStore.addResource(type, new Resource("classpath", "bgimages/" + i + ".jpg", CommonConstant.DEFAULT_TAG));
            }
        }
        return resourceStore;
    }
}