package com.chr.tcp.hander;

import com.chr.tcp.protocol.BizBuffer;
import io.netty.channel.ChannelHandlerContext;

import java.io.IOException;

/**
 * @Class BeanHander
 * @author: wanghao
 * @Date:2021/12/29 8:11
 * @Version 1.0
 */
public interface BeanHandler {
   Object handler(ChannelHandlerContext ctx, BizBuffer bizBuffer) throws Exception;

   /**
    * 自定义响应对象
    * @param msg
    * @return
    */
   byte [] custom(Object msg);
}
