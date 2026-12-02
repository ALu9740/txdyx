package com.txdyx.common.config;

import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.stp.StpUtil;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Sa-Token 鉴权配置
 *
 * @author Alu
 * @date 2026-10-09
 */
@Configuration
public class SaTokenConfig implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new SaInterceptor(handle -> {
            //登录校验：拦截全部 /api/**，认证,行为验证码,字典,服务协议,公告
            SaRouter.match("/api/**")
                    .notMatch(
                            "/api/auth/**",
                            "/api/captcha/**",
                            "/api/dict/**",
                            "/api/agreement/latest",
                            "/api/notice/**"
                    )
                    .check(r -> StpUtil.checkLogin());
            //管理端
            SaRouter.match("/api/admin/**")
                    .check(r -> StpUtil.checkRoleOr("super_admin", "admin","operator"));

            //系统设置（角色/菜单管理）
            SaRouter.match("/api/admin/sys/**")
                    .check(r -> StpUtil.checkRoleOr("super_admin"));
        })).addPathPatterns("/api/**");
    }
}