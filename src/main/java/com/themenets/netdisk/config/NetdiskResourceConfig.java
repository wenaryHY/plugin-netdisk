package com.themenets.netdisk.config;

import org.springframework.context.annotation.Configuration;
// 注意：如果编译错误，这些类可能在运行时可用
// 或者需要确保 Spring Web MVC 依赖正确配置
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 网盘插件静态资源配置
 *
 * @author ThemeNets
 * @since 1.0.0
 */
@Configuration
public class NetdiskResourceConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/plugins/netdisk/**")
            .addResourceLocations("classpath:/static/");
    }
}

