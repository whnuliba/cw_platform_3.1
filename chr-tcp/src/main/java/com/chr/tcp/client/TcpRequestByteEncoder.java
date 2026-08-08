package com.chr.tcp.client;

import com.chr.tcp.protocol.CurrentReadBuffer;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToByteEncoder;

import java.io.ByteArrayOutputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

public class TcpRequestByteEncoder  extends MessageToByteEncoder<RequsetEntity> {

    @Override
    protected void encode(ChannelHandlerContext arg0, RequsetEntity arg1, ByteBuf arg2) throws Exception {
        if(arg1==null ||null ==arg1.getBizCode() || null ==arg1.getData()  )
            return;
//	     if(!(arg1.getData() instanceof byte [] )|| !(arg1.getBizCode() instanceof byte []))
//		 {
//		    return;
//		 }
        if(!(arg1.getData() instanceof byte [] ) && arg1.getData() instanceof String){
            arg1.setData(arg1.getData().toString().getBytes("UTF-8"));
        }else if(!(arg1.getData() instanceof byte [] ) && arg1.getData() instanceof Serializable){
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            ObjectOutputStream oos = new ObjectOutputStream(bos);
            oos.writeObject(arg1.getData());
            oos.flush();
            oos.close();
            bos.close();
            byte[] data = bos.toByteArray();
            arg1.setData(data);
        }
        if(!(arg1.getBizCode() instanceof byte [] ) && arg1.getBizCode() instanceof String){
            arg1.setBizCode(arg1.getBizCode().toString().getBytes("UTF-8"));
        }
        byte [] data = (byte[]) arg1.getData();
        byte [] bizeCode = (byte[]) arg1.getBizCode();

//		if(bizeCode.length> CurrentReadBuffer.BIZ_CODE_LEN)
//			return;
        CurrentReadBuffer currentReadBuffer = new CurrentReadBuffer(bizeCode,data);
        byte [] dir = {0x1} ;
        currentReadBuffer.setDir(dir);
        arg2.writeBytes(currentReadBuffer.getPacketBytes());
    }

}
