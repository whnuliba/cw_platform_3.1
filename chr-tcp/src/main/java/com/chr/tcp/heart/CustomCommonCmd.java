package com.chr.tcp.heart;

import com.chr.tcp.protocol.CurrentReadBuffer;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;

/**
 * @Class CustomHeartbeatHandler
 * @author: wanghao
 * @Date:2021/12/31 8:15
 * @Version 1.0
 */
public class CustomCommonCmd {
    public static byte [] HEART_BIZ_CODE_S = "0000000000".getBytes();
    public static byte [] HEART_BIZ_CODE_C = "0000000001".getBytes();
    public final static String RECEIPT_DATA_CMD = "0000000010";
    /**
     * 异步指令不需要返回结果
     */
    public final static String RECEIPT_DATA_SYNC_CMD = "0000000011";

    public static byte [] HEART_DATA="hello".getBytes();

    public static void sengHeartC(ChannelHandlerContext context) {
        CurrentReadBuffer currentReadBuffer = new CurrentReadBuffer(HEART_BIZ_CODE_C,HEART_DATA);
        context.writeAndFlush(Unpooled.copiedBuffer(currentReadBuffer.getPacketBytes()));
    }
    public static void sengHeartS(ChannelHandlerContext context) {
        CurrentReadBuffer currentReadBuffer = new CurrentReadBuffer(HEART_BIZ_CODE_S,HEART_DATA);
        context.writeAndFlush(Unpooled.copiedBuffer(currentReadBuffer.getPacketBytes()));
    }

}
