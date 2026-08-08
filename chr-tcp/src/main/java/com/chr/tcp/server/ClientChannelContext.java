package com.chr.tcp.server;

import com.chr.tcp.client.RequsetEntity;
import com.chr.tcp.heart.CustomCommonCmd;
import com.chr.tcp.protocol.BizBuffer;
import com.chr.tcp.protocol.CurrentReadBuffer;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import io.netty.util.concurrent.Future;
import io.netty.util.concurrent.GenericFutureListener;

import java.nio.charset.Charset;
import java.util.Arrays;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

/**
 * @Author: wanghao
 * @Description: ClientChannelContext
 * @Date: Create in 19:02 2024/5/30
 * @Modified by: USER
 * @ProjectName: platform-4.0.0
 */
public class ClientChannelContext {
    private CountDownLatch countDownLatch;
    private ChannelHandlerContext channelHandlerContext;

    private MyGenericFutureListener myGenericFutureListener;
    private Function event;
    public Function getEvent(){
        return this.event;
    }
    private BizBuffer bizBuffer;
    private boolean waiting = false;

    public boolean isWaiting() {
        return waiting;
    }

    public void setWaiting(boolean waiting) {
        this.waiting = waiting;
    }

    public void setEvent(Function event) {
        this.event = event;
    }

    public MyGenericFutureListener getMyGenericFutureListener() {
        return myGenericFutureListener;
    }

    public void setMyGenericFutureListener(MyGenericFutureListener myGenericFutureListener) {
        this.myGenericFutureListener = myGenericFutureListener;
    }

    public CountDownLatch getCountDownLatch() {
        return countDownLatch;
    }

    public void setCountDownLatch(CountDownLatch countDownLatch) {
        this.countDownLatch = countDownLatch;
    }

    public ChannelHandlerContext getChannelHandlerContext() {
        return channelHandlerContext;
    }

    public void setChannelHandlerContext(ChannelHandlerContext channelHandlerContext) {
        this.channelHandlerContext = channelHandlerContext;
    }

    public ClientChannelContext(ChannelHandlerContext channelHandlerContext) {
        this.channelHandlerContext = channelHandlerContext;
    }
    public ChannelFuture send(RequsetEntity entity){
        entity.setBizCode(CustomCommonCmd.RECEIPT_DATA_SYNC_CMD);
        return channelHandlerContext.writeAndFlush(entity);
    }

    public ChannelFuture sendSync(RequsetEntity entity){
        entity.setBizCode(CustomCommonCmd.RECEIPT_DATA_SYNC_CMD);
        return channelHandlerContext.writeAndFlush(entity);
    }
    public synchronized byte [] send(byte [] bytes,long timeout){
        this.setWaiting(true);
        if(this.getCountDownLatch()==null || this.getCountDownLatch().getCount()==0){
            this.setCountDownLatch(new CountDownLatch(1));
        }
        RequsetEntity entity = new RequsetEntity();
        entity.setData(bytes);
        entity.setBizCode(CustomCommonCmd.RECEIPT_DATA_CMD);
        CurrentReadBuffer buf =new CurrentReadBuffer(CustomCommonCmd.RECEIPT_DATA_CMD.getBytes(),bytes);
        byte [] by = {0x2};
        buf.setDir(by);
        buf.frameHead = CurrentReadBuffer.TEXT_SEGMENT_HEAP;
        buf.footer = CurrentReadBuffer.TEXT_SEGMENT_FOOT;
        channelHandlerContext.writeAndFlush(Unpooled.copiedBuffer(buf.getPacketBytes()));
        CountDownLatch downLatch = this.getCountDownLatch();
        try {
            downLatch.await(timeout,TimeUnit.MILLISECONDS);
        } catch (InterruptedException e) {
            downLatch.countDown();
            throw new RuntimeException("wait timeout "+e.getMessage());
        }
        if(downLatch.getCount()>0){
            downLatch.countDown();
            throw new RuntimeException("wait timeout 超时未获取到数据");
        }
        BizBuffer buffer = getResponse();
        if(buffer==null)
            return null;
        return buffer.getSrc();
    }
    public synchronized byte [] send(byte [] bytes){
        return send(bytes,18000l);
    }
    public synchronized ClientChannelContext send(byte [] bytes, Function<byte [],Object> function){
        return send(bytes,18000l,function);
    }
    public synchronized ClientChannelContext send(byte [] bytes,long timeout, Function<byte [],Object> function){
        this.setWaiting(true);
        long start  = System.currentTimeMillis();
        while (this.isWaiting()){
            long stop  = System.currentTimeMillis();
            if((stop-start)>=timeout)
                break;
        }
        RequsetEntity entity = new RequsetEntity();
        entity.setData(bytes);
        entity.setBizCode(CustomCommonCmd.RECEIPT_DATA_CMD);
        CurrentReadBuffer buf =new CurrentReadBuffer(CustomCommonCmd.RECEIPT_DATA_CMD.getBytes(),bytes);
        buf.frameHead = CurrentReadBuffer.TEXT_SEGMENT_HEAP;
        buf.footer = CurrentReadBuffer.TEXT_SEGMENT_FOOT;
        byte [] by = {0x2};
        buf.setDir(by);
        ClientChannelContext context = this;
        channelHandlerContext.writeAndFlush(Unpooled.copiedBuffer(buf.getPacketBytes())).addListener(new GenericFutureListener<Future<? super Void>>() {
            @Override
            public void operationComplete(Future<? super Void> future) throws Exception {
                context.event = function;
            }
        });
        return this;
    }
    public ChannelFuture sendSync(byte []  bytes){
        RequsetEntity entity = new RequsetEntity();
        entity.setData(bytes);
        entity.setBizCode(CustomCommonCmd.RECEIPT_DATA_SYNC_CMD);
        CurrentReadBuffer buf =new CurrentReadBuffer(CustomCommonCmd.RECEIPT_DATA_SYNC_CMD.getBytes(),bytes);
        byte [] by = {0x3};
        buf.setDir(by);
        try {
            return channelHandlerContext.writeAndFlush(Unpooled.copiedBuffer(buf.getPacketBytes())).sync();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    public ChannelFuture sendAsync(Object data, Object bizCode) {
        RequsetEntity entity  =new  RequsetEntity(data,bizCode);
        return channelHandlerContext.writeAndFlush(entity).addListener(new ChannelFutureListener() {
            @Override
            public void operationComplete(ChannelFuture channelFuture) throws Exception {
                //System.out.println(channelFuture);
            }
        });
    }

    public ChannelFuture sendAsync(Object data, Object bizCode, Function function) {
        RequsetEntity entity  =new  RequsetEntity(data,bizCode);
        return channelHandlerContext.writeAndFlush(entity).addListener(new ChannelFutureListener() {
            @Override
            public void operationComplete(ChannelFuture channelFuture) throws Exception {
                function.apply(channelFuture);
            }
        });
    }

    public void responseNotice(CurrentReadBuffer currentReadBuffer,String charset){
        CountDownLatch countDownLatch =  this.getCountDownLatch();
        if(countDownLatch!=null)
            countDownLatch.countDown();
        BizBuffer bizBuffer = new BizBuffer(currentReadBuffer.read());
        bizBuffer.setCMD(currentReadBuffer.getBizCode());
        bizBuffer.setCharacter(Charset.forName(charset));
        this.bizBuffer=bizBuffer;
    }
    private   BizBuffer getResponse() {
        if(this.bizBuffer==null ||this.bizBuffer.getSrc()==null)
            return null;
        if(this.bizBuffer.getSrc().length==0)
            return this.bizBuffer;
        //读取完后清空数组
        BizBuffer buf = new BizBuffer();
        buf.setCharacter(this.bizBuffer.getCharacter());
        byte [] bs = new byte[this.bizBuffer.getSrc().length];
        System.arraycopy(this.bizBuffer.getSrc(), 0, bs, 0, bs.length);
        buf.setSrc(bs);
        this.bizBuffer=null;
        return buf;
    }
}
