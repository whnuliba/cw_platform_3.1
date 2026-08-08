package com.chr.tcp.server;

import io.netty.channel.ChannelHandlerContext;

/**
 * @Author: wanghao
 * @Description: ServerSendPacket
 * @Date: Create in 19:00 2024/5/30
 * @Modified by: USER
 * @ProjectName: platform-4.0.0
 */
public class ServerSendPacket {
    public void send(ClientChannelContext context,Object data){
        ChannelHandlerContext channelHandlerContext = context.getChannelHandlerContext();
        channelHandlerContext.writeAndFlush(data).addListener(context.getMyGenericFutureListener());
    }
}
