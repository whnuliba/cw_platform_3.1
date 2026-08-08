package com.chr.project.square.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;

@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class})
@EnableFeignClients
@ComponentScan(basePackages={"com"},
        excludeFilters = @ComponentScan.Filter(type = FilterType.REGEX,pattern = "com.hr.security.*"))
public class GatewayStartupApplication {

    public static void main(String[] args) {
        SpringApplication.run(GatewayStartupApplication.class, args);
    }

}
