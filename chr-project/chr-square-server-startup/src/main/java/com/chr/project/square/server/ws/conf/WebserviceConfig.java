package com.chr.project.square.server.ws.conf;

import com.chr.project.square.server.ws.WsInterfaceService;
import org.apache.cxf.Bus;
import org.apache.cxf.bus.spring.SpringBus;
import org.apache.cxf.transport.servlet.CXFServlet;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.apache.cxf.jaxws.EndpointImpl;
import javax.xml.ws.Endpoint;

/**
 * ClassName WebserviceConfig
 * Description
 * Create by 王浩
 * Date 2021/9/16 13:32
 */
@Configuration
public class WebserviceConfig {
    @Bean(name = Bus.DEFAULT_BUS_ID)
    public SpringBus springBus()
    {
        return  new SpringBus();
    }
    @Autowired
    private WsInterfaceService wsInterfaceService;
    @Bean
    public Endpoint endpoint() {
        EndpointImpl  endpoint=new EndpointImpl(springBus(), wsInterfaceService);//绑定要发布的服务
        endpoint.publish("/result"); //显示要发布的名称
        return endpoint;
    }
}
