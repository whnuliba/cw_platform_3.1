package com.chr.tcp.hander;

import com.chr.tcp.server.ClientChannelHolder;
import com.chr.tcp.service.InterfaceService;
import com.chr.tcp.service.ServerIdleStateNotice;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.timeout.IdleStateHandler;

import java.net.InetSocketAddress;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * @Author: wanghao
 * @Description: ServerIdleStateHandler
 * @Date: Create in 8:19 2024/5/30
 * @Modified by: USER
 * @ProjectName: platform-4.0.0
 */
public class ServerIdleStateHandler extends IdleStateHandler {
    public ServerIdleStateHandler(int readerIdleTimeSeconds, int writerIdleTimeSeconds, int allIdleTimeSeconds) {
        super(readerIdleTimeSeconds, writerIdleTimeSeconds, allIdleTimeSeconds);
    }

    public ServerIdleStateHandler(long readerIdleTime, long writerIdleTime, long allIdleTime, TimeUnit unit) {
        super(readerIdleTime, writerIdleTime, allIdleTime, unit);
    }

    public ServerIdleStateHandler(boolean observeOutput, long readerIdleTime, long writerIdleTime, long allIdleTime, TimeUnit unit) {
        super(observeOutput, readerIdleTime, writerIdleTime, allIdleTime, unit);
    }

    @Override
    public void handlerAdded(ChannelHandlerContext ctx) throws Exception {
        super.handlerAdded(ctx);
        //TODO 处理添加客户端
        List<? extends ServerIdleStateNotice> noticeList =InterfaceService.getObject(ServerIdleStateNotice.class);
        if(noticeList!=null && noticeList.size()>0){
            noticeList.forEach(notice->{
                notice.handlerAdded(ctx);
            });
        }
    }

    @Override
    public void handlerRemoved(ChannelHandlerContext ctx) throws Exception {
        super.handlerRemoved(ctx);
        //TODO 处理移除客户端
        ClientChannelHolder.remove(ctx);
        List<? extends ServerIdleStateNotice> noticeList =InterfaceService.getObject(ServerIdleStateNotice.class);
        if(noticeList!=null && noticeList.size()>0){
            noticeList.forEach(notice->{
                notice.handlerRemoved(ctx);
            });
        }

    }

    @Override
    public void channelRegistered(ChannelHandlerContext ctx) throws Exception {
        super.channelRegistered(ctx);
        //TODO 处理注册客户端
        ClientChannelHolder.add(ctx);
        List<? extends ServerIdleStateNotice> noticeList =InterfaceService.getObject(ServerIdleStateNotice.class);
        if(noticeList!=null && noticeList.size()>0){
            noticeList.forEach(notice->{
                notice.channelRegistered(ctx);
            });
        }
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        super.exceptionCaught(ctx, cause);
        ClientChannelHolder.remove(ctx);
        List<? extends ServerIdleStateNotice> noticeList =InterfaceService.getObject(ServerIdleStateNotice.class);
        if(noticeList!=null && noticeList.size()>0){
            noticeList.forEach(notice->{
                notice.exceptionCaught(ctx,cause);
            });
        }
    }
}
