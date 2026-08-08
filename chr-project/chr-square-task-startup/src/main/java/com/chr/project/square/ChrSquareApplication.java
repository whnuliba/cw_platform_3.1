package com.chr.project.square;

import com.chr.multds.dynamic.DynamicDataSourceRegister;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.context.annotation.Import;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@Import(DynamicDataSourceRegister.class)
@SpringBootApplication//(exclude={org.activiti.spring.boot.SecurityAutoConfiguration.class})
@ComponentScan(basePackages={"com.chr"})
@MapperScan({"com.chr.**.mapper"})
@EnableTransactionManagement
@EnableScheduling
@EnableAspectJAutoProxy
public class ChrSquareApplication {

	public static void main(String[] args) {
		SpringApplication.run(ChrSquareApplication.class, args);
	}

}
