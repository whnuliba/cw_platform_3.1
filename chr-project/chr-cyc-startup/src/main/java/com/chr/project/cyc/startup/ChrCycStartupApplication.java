package com.chr.project.cyc.startup;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class})//, RedisAutoConfiguration.class
@ComponentScan(basePackages={"com.chr"})
public class ChrCycStartupApplication {

    public static void main(String[] args) {
        SpringApplication.run(ChrCycStartupApplication.class, args);
    }

}
