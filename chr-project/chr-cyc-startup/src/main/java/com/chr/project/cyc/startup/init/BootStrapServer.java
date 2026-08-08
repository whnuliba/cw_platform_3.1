package com.chr.project.cyc.startup.init;

import com.chr.tcp.server.TcpSocketServer;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * @Class BootStrapServer
 * @author: wanghao
 * @Date:2021/12/28 9:36
 * @Version 1.0
 */
@Component
public class BootStrapServer implements CommandLineRunner {
    @Override
    public void run(String... args) throws Exception {
//        new Thread(new Runnable() {
//            @Override
//            public void run() {
//                int port = 8080;
//                if (args.length > 0) {
//                    port = Integer.parseInt(args[0]);
//                } else {
//                    port = 8080;
//                }
//                new TcpSocketServer(port,"com.chr.project.cyc.startup.biz").start();
//            }
//        }).start();

    }
}
