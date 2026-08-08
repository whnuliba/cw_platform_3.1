package com.chr.project.square.server.Swagger2;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import springfox.documentation.builders.ApiInfoBuilder;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.service.ApiInfo;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.plugins.Docket;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

/**
 * Swagger2配置类
 * 在与spring boot集成时，放在与Application.java同级的目录下。
 * 通过@Configuration注解，让Spring来加载该类配置。
 * 再通过@EnableSwagger2注解来启用Swagger2。
 */
@Configuration
@EnableSwagger2
public class Swagger2 {
    @Bean
    public Docket createMesServerRestApi() {
        return new Docket(DocumentationType.SWAGGER_2)
                .groupName("FMS接口文档")
                .apiInfo(apiMesServerInfo())
                .select()
                .apis(RequestHandlerSelectors.basePackage("com.chr.project.square.server"))
                .paths(PathSelectors.any())////如果是线上环境，添加路径过滤，设置为全部都不符合
                .build();
    }
    private ApiInfo apiMesServerInfo() {
        return new ApiInfoBuilder()
                .title("FMS接口文档")
                .description("更多问题请联系系统管理员")
                .build();
    }
}