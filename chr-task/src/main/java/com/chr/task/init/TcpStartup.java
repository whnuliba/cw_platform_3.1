package com.chr.task.init;

import com.chr.common.utils.LogUtils;
import com.chr.tcp.server.TcpSocketServer;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.util.ArrayList;
import java.util.List;

/**
 * @Class TcpStartup
 * @author: wanghao
 * @Date:2022/9/30 8:10
 * @Version 1.0
 */
@Component
@ConfigurationProperties(
        prefix = "hpc.tcp",
        ignoreUnknownFields = true
)
public class TcpStartup {

    private int port;
    private List<String> pkg;
    private TcpSocketServer tcpSocketServer;
    @PostConstruct
    public void startup(){
        if(pkg==null){
            pkg = new ArrayList<>();
        }
        //默认处理器
        pkg.add("com.chr.task.processor");
        tcpSocketServer = new TcpSocketServer(port,pkg.toArray(new String[pkg.size()]));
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

    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        this.port = port;
    }
}
