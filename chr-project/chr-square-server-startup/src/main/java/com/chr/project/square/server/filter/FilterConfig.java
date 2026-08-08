package com.chr.project.square.server.filter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @description: some desc
 * @className FilterConfig
 * @author: wanghao
 * @email: wangh@chr-group.net
 * @date: 2021/11/19 9:14
 */
@Configuration
public class FilterConfig {

    @Autowired
    HttpServletRequestFilter httpServletRequestFilter;

    @Bean
    public HttpServletRequestFilter getHttpServletRequestFilter() {
        return new HttpServletRequestFilter();
    }
    @Bean
    public FilterRegistrationBean registrationProjectFilter() {
        FilterRegistrationBean registration = new FilterRegistrationBean();
        registration.setFilter(httpServletRequestFilter);
        registration.addUrlPatterns("/bus/api/*");
//        registration.addUrlPatterns("/bus/monitor/*");
        return registration;
    }
}
