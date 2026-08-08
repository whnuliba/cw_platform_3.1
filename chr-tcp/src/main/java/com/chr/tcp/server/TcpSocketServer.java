package com.chr.tcp.server;

import com.chr.tcp.client.TcpRequestByteEncoder;
import com.chr.tcp.decode.DataPacketParsingDecoder;
import com.chr.tcp.hander.ServerIdleStateHandler;
import com.chr.tcp.ioc.BeanContainer;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.timeout.IdleStateHandler;

import java.net.InetSocketAddress;
import java.nio.charset.Charset;

/**
 * @Class TcpSocketServer
 * @author: wanghao
 * @Date:2021/12/28 8:22
 * @Version 1.0
 */
public class TcpSocketServer {
    private   EventLoopGroup bossGroup;
    private   EventLoopGroup workerGroup;
    private   int max = 6000;
    private  String charset = Charset.defaultCharset().name();
    private int port;
    private String ip;

    public TcpSocketServer(int port) {
        //启动业务IOC
        this.port = port;
    }

    public TcpSocketServer(int port,String pkg) {
        //启动业务IOC
        BeanContainer.initBean(pkg);
        this.port = port;
    }

    public TcpSocketServer(int port,String ... pkgs) {
        //启动业务IOC
        if(pkgs!=null && pkgs.length>0){
            for (String pkg : pkgs)
                BeanContainer.initBean(pkg);
        }
        this.port = port;
    }

    public TcpSocketServer(int port,String charset,String pkg,int max ) {
        //启动业务IOC
        BeanContainer.initBean(pkg);
        this.port = port;
        this.max = max;
    }

    public TcpSocketServer(String ip,int port,String charset,String pkg,int max ) {
        //启动业务IOC
        BeanContainer.initBean(pkg);
        this.port = port;
        this.ip = ip;
        this.charset = charset;
        this.max = max;
    }

    public TcpSocketServer(String ip,int port,String pkg,int max) {
        //启动业务IOC
        BeanContainer.initBean(pkg);
        this.port = port;
        this.ip = ip;
        this.charset = charset;
        this.max = max;
    }



    public void close(){
        bossGroup.shutdownGracefully();
        workerGroup.shutdownGracefully();
    }

    public void start(){
        bossGroup = new NioEventLoopGroup(2);
        workerGroup = new NioEventLoopGroup();
        try {
            ServerBootstrap sbs = new ServerBootstrap().group(bossGroup,workerGroup).channel(NioServerSocketChannel.class).localAddress(new InetSocketAddress(port))
                    .childHandler(new ChannelInitializer<SocketChannel>() {

                        protected void initChannel(SocketChannel ch) throws Exception {
                            ch.pipeline().addLast(new ServerIdleStateHandler(10, 0, 0));
                            ch.pipeline().addLast(new DataPacketParsingDecoder(charset));
//                            ch.pipeline().addLast(new TcpRequestByteEncoder());
                        };

                    }).option(ChannelOption.SO_BACKLOG, max)
                    .childOption(ChannelOption.SO_KEEPALIVE, true);
            // 绑定端口，开始接收进来的连接
            ChannelFuture future = sbs.bind(port).sync();
            //future.channel().closeFuture().sync();
        } catch (Exception e) {
            bossGroup.shutdownGracefully();
            workerGroup.shutdownGracefully();
        }
    }
}
