package com.chr.tcp.hander;

import com.chr.tcp.client.DefaultTcpConnection;
import com.chr.tcp.client.TcpConnection;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.timeout.IdleStateHandler;

import java.util.concurrent.TimeUnit;

/**
 * @Author: wanghao
 * @Description: ServerIdleStateHandler
 * @Date: Create in 8:19 2024/5/30
 * @Modified by: USER
 * @ProjectName: platform-4.0.0
 */
public class ClientIdleStateHandler extends IdleStateHandler {
    private DefaultTcpConnection connection =null;
    public ClientIdleStateHandler(int readerIdleTimeSeconds, int writerIdleTimeSeconds, int allIdleTimeSeconds, DefaultTcpConnection connection) {
        super(readerIdleTimeSeconds, writerIdleTimeSeconds, allIdleTimeSeconds);
        this.connection = connection;
    }

    public ClientIdleStateHandler(long readerIdleTime, long writerIdleTime, long allIdleTime, TimeUnit unit) {
        super(readerIdleTime, writerIdleTime, allIdleTime, unit);
    }

    public ClientIdleStateHandler(boolean observeOutput, long readerIdleTime, long writerIdleTime, long allIdleTime, TimeUnit unit) {
        super(observeOutput, readerIdleTime, writerIdleTime, allIdleTime, unit);
    }

    @Override
    public void handlerAdded(ChannelHandlerContext ctx) throws Exception {
        super.handlerAdded(ctx);
        //TODO 处理添加服务端
    }

    @Override
    public void handlerRemoved(ChannelHandlerContext ctx) throws Exception {
        super.handlerRemoved(ctx);
        if(this.connection!=null)
        {
            this.connection.isClose=true;
            this.connection.available=false;
        }
        //TODO 处理移除服务端
    }

    @Override
    public void channelRegistered(ChannelHandlerContext ctx) throws Exception {
        super.channelRegistered(ctx);
        if(this.connection!=null)
        {
            this.connection.isClose=false;
            this.connection.available=true;
        }
        //TODO 处理注册服务端
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        super.exceptionCaught(ctx, cause);
        if(this.connection!=null)
        {
            this.connection.isClose=true;
            this.connection.available=false;
        }
    }
}
