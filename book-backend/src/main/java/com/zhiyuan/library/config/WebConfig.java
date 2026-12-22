package com.zhiyuan.library.config;

import jakarta.annotation.Resource;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.PathMatchConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * MVC 全局配置：为业务控制器统一添加 /api 前缀，并注册请求日志与 JWT 鉴权拦截器。
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private static final String API_PREFIX = "/api";

    /** 匿名白名单路径：不经过 JWT 拦截器 */
    private static final String[] PUBLIC_PATHS = {
            "/api/health",
            "/api/auth/login",
            "/api/v3/api-docs/**",
            "/api/swagger-ui.html",
            "/api/swagger-ui/**",
            "/api/doc.html",
            "/api/webjars/**",
            "/api/favicon.ico"
    };

    @Resource
    private RequestLoggingInterceptor requestLoggingInterceptor;
    @Resource
    private JwtInterceptor jwtInterceptor;

    /** 为业务 @RestController 自动添加 /api 统一前缀（排除文档框架内置控制器） */
    @Override
    public void configurePathMatch(PathMatchConfigurer configurer) {
        configurer.addPathPrefix(API_PREFIX, clazz -> clazz.isAnnotationPresent(RestController.class)
                && !clazz.getPackage().getName().contains("springfox")
                && !clazz.getPackage().getName().contains("springdoc")
                && !clazz.getPackage().getName().contains("swagger")
                && !clazz.getPackage().getName().contains("doc"));
    }

    /** 按顺序注册请求日志拦截器与 JWT 鉴权拦截器 */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(requestLoggingInterceptor)
                .addPathPatterns(API_PREFIX + "/**");
        registry.addInterceptor(jwtInterceptor)
                .addPathPatterns(API_PREFIX + "/**")
                .excludePathPatterns(PUBLIC_PATHS);
    }
}
