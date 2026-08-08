package com.chr.project.cyc.startup.init;

import com.chr.common.utils.LogUtils;
import com.chr.tcp.server.TcpSocketServer;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;

/**
 * @Class NettyStartup
 * @author: wanghao
 * @Date:2021/12/30 8:39
 * @Version 1.0
 */
@Component
public class NettyStartup {
    private int port = 8080;
    private TcpSocketServer tcpSocketServer;
    @PostConstruct
    public void startup(){
        tcpSocketServer = new TcpSocketServer(port,"com.chr.project.cyc.startup.biz");
        tcpSocketServer.start();
        LogUtils.getInstance(this.getClass()).info("netty "+port+" 启动成功");
    }
    @PreDestroy
    public void destroy(){
        if(tcpSocketServer!=null){
            tcpSocketServer.close();
            LogUtils.getInstance(this.getClass()).info("netty "+port+" 关闭成功");
        }
    }
}
