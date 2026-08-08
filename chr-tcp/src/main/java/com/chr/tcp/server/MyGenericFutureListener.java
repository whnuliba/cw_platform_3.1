package com.chr.tcp.server;

import io.netty.channel.ChannelFuture;
import io.netty.util.concurrent.GenericFutureListener;

/**
 * @Author: wanghao
 * @Description: MyGenericFutureListener
 * @Date: Create in 19:16 2024/5/30
 * @Modified by: USER
 * @ProjectName: platform-4.0.0
 */
public class MyGenericFutureListener implements GenericFutureListener<ChannelFuture> {
    @Override
    public void operationComplete(ChannelFuture  t) throws Exception {

    }
}
