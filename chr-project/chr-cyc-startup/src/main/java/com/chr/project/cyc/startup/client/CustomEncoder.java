package com.chr.project.cyc.startup.client;

import com.chr.tcp.protocol.CurrentReadBuffer;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToByteEncoder;

import java.nio.charset.Charset;

/**
 * @Class CustomEncoder
 * @author: wanghao
 * @Date:2021/12/29 14:16
 * @Version 1.0
 */
public class CustomEncoder  extends MessageToByteEncoder<Object> {
    @Override
    protected void encode(ChannelHandlerContext ctx, Object msg, ByteBuf out) throws Exception {
        if(msg == null){
            throw new Exception("msg is null");
        }
        String s0 = "AAAAAAAAAAAAAAAAAAAA";
        String s1 = "BBBBBBBBBBBBBBBBBBBB";
        String s2 = "CCCCCCCCCCCCCCCCCCCC";
        String [] s = {s0,s1,s2};
                for(int j = 0 ;j<100;j++){
                    for(int i = 0;i<3;i++){
                        String mm = "";
                        //out.writeBytes(s2.getBytes(Charset.forName("UTF-8")));
                        mm =s[i] ;//msg.getContent();
                        CurrentReadBuffer cBuffuer = new CurrentReadBuffer();
                        cBuffuer.setReadLen(mm.getBytes(Charset.forName("UTF-8")).length);
                        cBuffuer.push(mm.getBytes(Charset.forName("UTF-8")));
                        byte [] biz = new byte[10];
                        String post = "POST"+i;
                        if(i==0)
                            post = "POST";
                        byte [] b = post.getBytes(Charset.forName("UTF-8"));
                        System.arraycopy(b, 0, biz, 0, b.length);
                        cBuffuer.setBizCode(biz);
                        cBuffuer.setCheckCode(cBuffuer.getCalcCRCByte());
                        out.writeBytes(cBuffuer.getPacketBytes());
                        out.writeBytes("\n\r".getBytes(Charset.forName("UTF-8")));
                    }
            }


    }
}
