package com.chr.tcp.hander;

import com.alibaba.fastjson.JSON;
import com.chr.common.StringUtil;
import com.chr.common.result.Result;
import com.chr.tcp.heart.CustomCommonCmd;
import com.chr.tcp.ioc.BizBean;
import com.chr.tcp.protocol.BizBuffer;
import com.chr.tcp.protocol.CurrentReadBuffer;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.charset.Charset;
import java.util.Arrays;

/**
 * @Class AbstractBizHandler
 * @author: wanghao
 * @Date:2021/12/29 8:20
 * @Version 1.0
 */
public abstract class AbstractBizHandler implements BeanHandler {
    protected String bizCode(){
        String val = "";
        Service code = this.getClass().getAnnotation(Service.class);
        if(code != null)
            return val = code.value();
        Component code1 = this.getClass().getAnnotation(Component.class);
        if(code1 != null)
            return val = code1.value();
        Repository code2 = this.getClass().getAnnotation(Repository.class);
        if(code2 != null)
            return val = code2.value();
        BizBean bizBeanAnnotation =  this.getClass().getAnnotation(BizBean.class);
        val = bizBeanAnnotation.value();
        if(!StringUtil.isNoneEmpty(val))
            val = bizBeanAnnotation.name();
        return val;
    }
    private CurrentReadBuffer setResponsePacket(String data, Charset charset) throws Exception {
        return new CurrentReadBuffer(bizCode(),data,charset);
    }

    private CurrentReadBuffer setResponsePacket(String data) throws Exception {
        return new CurrentReadBuffer(bizCode(),data);
    }

    private CurrentReadBuffer setResponsePacket(byte [] data, Charset charset) throws Exception {
        return new CurrentReadBuffer(bizCode().getBytes(charset),(byte [])data);
    }

    private CurrentReadBuffer setResponsePacket(byte [] data) throws Exception {
        return new CurrentReadBuffer(bizCode().getBytes(),(byte [])data);
    }

    @Override
    public byte[] custom(Object msg) {
        return (byte[])msg;
    }

    @Override
    public Object handler(ChannelHandlerContext ctx, BizBuffer bizBuffer) throws Exception {
        Object body =  bizHandler(bizBuffer);
        Charset charset = Charset.defaultCharset();
        //不需要回传到服务短消息
        Object o = body;
        if(o==null)
            return null;
        if(body instanceof  ResponseEntity){
            ResponseEntity responseEntity = (ResponseEntity) o;
            charset =responseEntity.getCharset();
            o = responseEntity.getData();
        }

        if(o instanceof String)
        {
            CurrentReadBuffer buf = setResponsePacket(o.toString(),charset);
            if(!Arrays.equals(bizBuffer.getCMD(), CustomCommonCmd.RECEIPT_DATA_SYNC_CMD.getBytes()))
                ctx.writeAndFlush(Unpooled.copiedBuffer(buf.getPacketBytes()));
        }
        else if(o instanceof Result)
        {
            CurrentReadBuffer buf = setResponsePacket(JSON.toJSONString(o.toString()),charset);
            if(!Arrays.equals(bizBuffer.getCMD(), CustomCommonCmd.RECEIPT_DATA_SYNC_CMD.getBytes()))
                ctx.writeAndFlush(Unpooled.copiedBuffer(buf.getPacketBytes()));
        }
        else if(o instanceof byte[]){
            CurrentReadBuffer buf = setResponsePacket(custom(o));
            if(!Arrays.equals(bizBuffer.getCMD(), CustomCommonCmd.RECEIPT_DATA_SYNC_CMD.getBytes()))
                ctx.writeAndFlush(Unpooled.copiedBuffer(buf.getPacketBytes()));
        }
        else if(o instanceof InputStream){
            InputStream inputStream = (InputStream) o;
            int len = inputStream.read();
            byte[] b = new byte[inputStream.available()];
            while ((len = inputStream.read())!=-1){
                inputStream.read(b,0,len);
            }
            inputStream.close();
            CurrentReadBuffer buf = setResponsePacket(b);
            if(!Arrays.equals(bizBuffer.getCMD(), CustomCommonCmd.RECEIPT_DATA_SYNC_CMD.getBytes()))
                ctx.writeAndFlush(Unpooled.copiedBuffer(buf.getPacketBytes()));
        }
        else if(o instanceof Object){
            ByteArrayOutputStream byt=new ByteArrayOutputStream();
            ObjectOutputStream obj=new ObjectOutputStream(byt);
            obj.writeObject(o);
            byte[] bytes=byt.toByteArray();
            CurrentReadBuffer buf = setResponsePacket(bytes);
            if(!Arrays.equals(bizBuffer.getCMD(), CustomCommonCmd.RECEIPT_DATA_SYNC_CMD.getBytes()))
                ctx.writeAndFlush(Unpooled.copiedBuffer(buf.getPacketBytes()));
        }
        else{
            CurrentReadBuffer buf = setResponsePacket((byte[])o);
            if(!Arrays.equals(bizBuffer.getCMD(), CustomCommonCmd.RECEIPT_DATA_SYNC_CMD.getBytes()))
                ctx.writeAndFlush(Unpooled.copiedBuffer(buf.getPacketBytes()));
        }
        return o;
    }
    protected abstract Object bizHandler(BizBuffer bizBuffer) throws IOException;
}
