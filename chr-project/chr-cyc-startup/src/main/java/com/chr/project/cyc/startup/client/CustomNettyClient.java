package com.chr.project.cyc.startup.client;

import java.util.concurrent.TimeUnit;

import com.chr.tcp.decode.ClientCommonDecoder;
import com.chr.tcp.ioc.ClientBeanContainer;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;

public class CustomNettyClient {
    public static final String HOST = System.getProperty("host", "10.2.104.24");
    static final int PORT = Integer.parseInt(System.getProperty("port", "8080"));
    static final int SIZE = Integer.parseInt(System.getProperty("size", "256"));
    //@PostConstruct
    public static void  start() throws InterruptedException{
        ClientBeanContainer.initBean("com.chr.tcp.client.biz");
        EventLoopGroup group = new NioEventLoopGroup();

        try {
            Bootstrap b = new Bootstrap();
            b.group(group)
                    .channel(NioSocketChannel.class)
                    .option(ChannelOption.TCP_NODELAY, true)
                    .handler(new ChannelInitializer<SocketChannel>() {
                        @Override
                        public void initChannel(SocketChannel ch) throws Exception {
                            ch.pipeline().addLast(new ClientCommonDecoder());
                            ch.pipeline().addLast(new CustomEncoder());
                        }
                    });
            ChannelFuture future = b.connect(HOST, PORT).sync();

            future.channel().writeAndFlush("Hello Netty Server ,I am a common client");

            future.channel().closeFuture().sync();

            future.addListener((ChannelFutureListener) future1 -> {
                if (future1.isSuccess()) {
                    //log.info("连接Netty服务端成功");
                    System.out.println("连接Netty服务端成功");

                } else {
                    System.out.println("连接失败，进行断线重连");
                    future1.channel().eventLoop().schedule(() -> {
                        try {
                            start();
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                    }, 20, TimeUnit.SECONDS);
                }
            });

        } finally {
            group.shutdownGracefully();
        }

    }
}
