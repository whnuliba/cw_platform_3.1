package com.chr.tcp.service;

import io.netty.channel.ChannelHandlerContext;

/**
 * @Author: wanghao
 * @Description: ServerIdleStateNotice
 * @Date: Create in 11:13 2024/6/6
 * @Modified by: USER
 * @ProjectName: platform-4.0.0
 */
public interface ServerIdleStateNotice {
     void handlerAdded(ChannelHandlerContext ctx);
     void handlerRemoved(ChannelHandlerContext ctx);
     void channelRegistered(ChannelHandlerContext ctx);
     void exceptionCaught(ChannelHandlerContext ctx, Throwable cause);
}
