package com.chr.project.square.fms.his.startup.config;

import com.chr.sso.filter.AuthFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurationSupport;

/**
 * @author wanghao
 * @date 2021/6/21 13:16
 * VERSION 1.0
 */
//implements WebMvcConfigurer
@Configuration
public class WebAppConfig extends WebMvcConfigurationSupport {
    @Bean
    public HandlerInterceptor getAuthFilter(){
        return new AuthFilter();
    }
    @Override
    protected void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/swagger-ui.html").addResourceLocations("classpath:/META-INF/resources/");
        registry.addResourceHandler("/doc.html").addResourceLocations("classpath:/META-INF/resources/");
        registry.addResourceHandler("/webjars/**").addResourceLocations("classpath:/META-INF/resources/webjars/");
        registry.addResourceHandler("/swagger/**").addResourceLocations("classpath:/static/swagger/");
        registry.addResourceHandler("/v2/api-docs/**").addResourceLocations("classpath:/static/swagger/");
        registry.addResourceHandler("/**").addResourceLocations("classpath:/static/");
        registry.addResourceHandler("/pages/**").addResourceLocations("classpath:/static/pages/");
        registry.addResourceHandler("/csrf");
        // 解决静态资源文件无法被搜索的问题
        super.addResourceHandlers(registry);
    }

    @Override
    protected void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(getAuthFilter()).addPathPatterns("/**");
        super.addInterceptors(registry);
    }
}
