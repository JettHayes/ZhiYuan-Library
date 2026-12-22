package com.zhiyuan.library.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Knife4j / OpenAPI 3 文档配置：仅在 {@code knife4j.enable=true} 时启用（生产环境自动关闭）。
 */
@Configuration
@ConditionalOnProperty(name = "knife4j.enable", havingValue = "true")
public class Knife4jConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String metaRes = "classpath:/META-INF/resources/";
        registry.addResourceHandler("/api/webjars/**")
                .addResourceLocations("classpath:/META-INF/resources/webjars/")
                .resourceChain(false);
        registry.addResourceHandler("/api/swagger-ui/**")
                .addResourceLocations(metaRes)
                .resourceChain(false);
        registry.addResourceHandler("/api/*")
                .addResourceLocations(metaRes)
                .resourceChain(false);
    }

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI().info(new Info()
                .title("ZhiYuan-Library Starter API")
                .description("知源全栈脚手架后端接口文档（Knife4j / OpenAPI 3）")
                .version("1.0"));
    }
}
