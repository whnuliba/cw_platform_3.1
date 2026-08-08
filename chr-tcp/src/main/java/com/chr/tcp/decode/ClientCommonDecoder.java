package com.chr.tcp.decode;

import com.chr.common.utils.LogUtils;
import com.chr.tcp.client.ParsingPacketChannel;
import com.chr.tcp.hander.BeanHandler;
import com.chr.tcp.heart.CustomCommonCmd;
import com.chr.tcp.ioc.ClientBeanContainer;
import com.chr.tcp.protocol.BizBuffer;
import com.chr.tcp.protocol.CurrentReadBuffer;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelId;
import io.netty.handler.codec.ByteToMessageDecoder;
import io.netty.handler.timeout.IdleStateEvent;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
 * @Class ClientDataPacketParseingDecoder
 * @author: wanghao
 * @Date:2021/12/29 14:22
 * @Version 1.0
 */
public class ClientCommonDecoder extends ByteToMessageDecoder {
    @Override
    protected void decode(ChannelHandlerContext arg0, ByteBuf arg1, List<Object> arg2) throws Exception {
        ChannelId cId =arg0.channel().id();
        String id = cId.asLongText();
        CurrentReadBuffer cBuffuer = ParsingPacketChannel.getChannel(id);
        ExecParse(arg0,arg1,cBuffuer);
        if(cBuffuer.getDataLen()==cBuffuer.read().length) {
            arg2.add(cBuffuer.read());
        }
    }
    /***
     *  心跳的实现部分
     * @param ctx
     * @throws Exception
     */
    @Override
    public void channelActive(ChannelHandlerContext ctx) throws Exception {
        LogUtils.getInstance(this.getClass()).info("---" + ctx.channel().remoteAddress() + " is active---");
        super.channelActive(ctx);
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
        LogUtils.getInstance(this.getClass()).info("---" + ctx.channel().remoteAddress() + " is inactive---");
        super.channelInactive(ctx);
    }

    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) throws Exception {
        // IdleStateHandler 所产生的 IdleStateEvent 的处理逻辑.
        if (evt instanceof IdleStateEvent) {
            IdleStateEvent e = (IdleStateEvent) evt;
            switch (e.state()) {
                case READER_IDLE:
                    handleReaderIdle(ctx);
                    break;
                case WRITER_IDLE:
                    handleWriterIdle(ctx);
                    break;
                case ALL_IDLE:
                    handleAllIdle(ctx);
                    break;
                default:
                    break;
            }
        }
    }
    protected void handleReaderIdle(ChannelHandlerContext ctx) {
        LogUtils.getInstance(this.getClass()).info("---READER_IDLE---");
        ctx.close();
    }
    protected void handleWriterIdle(ChannelHandlerContext ctx) {
        LogUtils.getInstance(this.getClass()).info("---WRITER_IDLE---");
    }
    protected void handleAllIdle(ChannelHandlerContext ctx) {
        LogUtils.getInstance(this.getClass()).info("---ALL_IDLE---");
    }
    private void ExecParse(ChannelHandlerContext ctx, ByteBuf buffer,CurrentReadBuffer cBuffuer) throws IOException {

        ByteBuf buf = buffer;
        if(cBuffuer.getReadLen()==0){
            parseHeadFrame(ctx,buf,cBuffuer);
        }
        else{
            parseDataFrame(ctx,buf,cBuffuer);
        }
    }
    /**
     * CRC校验部分
     * @param cReadBuffuer
     * @return
     */
    private boolean CRCCheck(CurrentReadBuffer cReadBuffuer){
        byte [] crc = cReadBuffuer.getCalcCRCByte();
        return Arrays.equals(cReadBuffuer.getCheckCode(), crc);
    }
    /**
     * 缓冲区剩余的数据量刚好能组成一个完成的数据包
     * @param ctx
     * @param buffer 缓冲区
     * @param dataOffsetSize 数据段的偏移量
     * @param dataLen 数据长度
     * @param cReadBuffuer 当前解析的业务缓冲区
     * @throws IOException
     */
    private void bufferHasMargin(ChannelHandlerContext ctx,ByteBuf buffer,int dataOffsetSize,int dataLen,CurrentReadBuffer cReadBuffuer,boolean isHead) throws IOException{

        int size = isHead?dataOffsetSize+ cReadBuffuer.getOffsetSize():dataOffsetSize;
        //有限判断数据长度和包长是否已经一致了
        if(cReadBuffuer.getDataLen() ==cReadBuffuer.read().length){
            //说明就只要包尾没有判断了
            int footerSize = buffer.readableBytes();
            //包尾还未准备好
            if(footerSize<cReadBuffuer.read().length)
                return;
            byte [] foot = new byte[cReadBuffuer.getFooter().length];
            buffer.readBytes(foot,0,cReadBuffuer.getFooter().length);
            if(isFooter(foot,cReadBuffuer)){
                completeParse(ctx,buffer,dataOffsetSize,cReadBuffuer.getFooter().length,cReadBuffuer);
                return;
            }

        }

        byte [] dataBuf = new byte[dataLen];
        buffer.readBytes(dataBuf);
        cReadBuffuer.push(dataBuf);
        if(!isHead && dataOffsetSize==dataLen)
            return;
        //判断是否有收到包尾
        int packetFooterLen =buffer.readableBytes();
        if(packetFooterLen>=cReadBuffuer.getFooter().length){
            //再次解析包尾
            byte [] foot = new byte[cReadBuffuer.getFooter().length];
            buffer.readBytes(foot,0,cReadBuffuer.getFooter().length);
            if(isFooter(foot,cReadBuffuer)){
                completeParse(ctx,buffer,size,cReadBuffuer.read().length+cReadBuffuer.getFooter().length,cReadBuffuer);
                return;
            }
        }else{
            //包尾还没有收完
            //把没有解析的数据，重新放回buffer,调整buf
            //byte [] notRead = new byte[size-dataLen];
            byte [] notRead = new byte[buffer.readableBytes()];
            buffer.readBytes(notRead);
            buffer.clear();
            buffer.writeBytes(notRead);
        }

    }

    private void completeParse(ChannelHandlerContext ctx,ByteBuf buffer,int dataOffsetSize,int dataLen,CurrentReadBuffer cReadBuffuer) throws IOException {
        if(CRCCheck(cReadBuffuer)){
            completeParsePacket(ctx,cReadBuffuer);
            cReadBuffuer.clearData();
            cReadBuffuer.setReadLen(0);
            //把没有解析的数据，重新放回buffer
            if(dataOffsetSize-dataLen>0){
                //启动第二次第二次解析
                int len = buffer.readableBytes();
                if(len>=cReadBuffuer.getOffsetSize())
                    parseHeadFrame(ctx,buffer,cReadBuffuer);
                else {
                    //重置
                    // byte [] notRead = new byte[dataOffsetSize-buffer.readerIndex()];
                    byte [] notRead = new byte[buffer.readableBytes()];
                    buffer.readBytes(notRead);
                    buffer.clear();
                    buffer.writeBytes(notRead);
                }
            }
            return;
        }
        //CRC校验不通过
        cReadBuffuer.clearData();
        cReadBuffuer.setReadLen(0);
        //相应客户端事件
        //TODO
    }

    private boolean isFooter(byte [] src ,CurrentReadBuffer cReadBuffer){
        if(Arrays.equals(src,cReadBuffer.getFooter()))
            return true;
        //清空数据，校验不通过
        cReadBuffer.clearData();
        cReadBuffer.setReadLen(0);
        return false;
    }
    private void actualDataPacketParse(ChannelHandlerContext ctx,ByteBuf buffer,int bufferSize,CurrentReadBuffer cReadBuffuer) throws IOException{

        int dataLen = buffer.readInt();
        cReadBuffuer.setReadLen(dataLen);
        int dataOffsetSize = bufferSize-cReadBuffuer.getOffsetSize();

        //校验码和业务码
        byte[] checkCode = new byte[cReadBuffuer.getCheckCode().length];
        buffer.readBytes(checkCode,0,cReadBuffuer.getCheckCode().length);
        cReadBuffuer.setCheckCode(checkCode);

        //校验码和业务码
        byte[] bizCode = new byte[cReadBuffuer.getBizCode().length];
        buffer.readBytes(bizCode,0,cReadBuffuer.getBizCode().length);
        cReadBuffuer.setBizCode(bizCode);
        if(dataLen>dataOffsetSize){
            byte [] dataBuf = new byte[dataOffsetSize];
            buffer.readBytes(dataBuf);
            cReadBuffuer.push(dataBuf);
        }else{
            //这里需要判断包尾是否满足了
            bufferHasMargin(ctx,buffer,dataOffsetSize+cReadBuffuer.getOffsetSize(),dataLen,cReadBuffuer,true);
        }
    }

    private void parseDataFrame(ChannelHandlerContext ctx,ByteBuf buffer,CurrentReadBuffer cReadBuffuer) throws IOException{
        int bufferSize = buffer.readableBytes();
        int dataLen = cReadBuffuer.getReadLen();
        if(dataLen>bufferSize){
            byte [] dataBuf = new byte[bufferSize];
            buffer.readBytes(dataBuf);
            cReadBuffuer.push(dataBuf);
        }else{
            bufferHasMargin(ctx,buffer,bufferSize,dataLen,cReadBuffuer,false);
        }
    }

    private void parseHeadFrame(ChannelHandlerContext ctx,ByteBuf buffer,CurrentReadBuffer cReadBuffuer) throws IOException{
        int bufferSize = buffer.readableBytes();
        //数据没有准备好
        if(bufferSize<cReadBuffuer.getOffsetSize()){
            return;
        }
        //读取包的帧头
        if(isFrameHead(buffer,cReadBuffuer))
        {
            actualDataPacketParse(ctx,buffer,bufferSize,cReadBuffuer);
        }else{
            //不是帧头
            while(true){
                int bufSize = buffer.readableBytes();
                if(bufSize==0)
                {
                    buffer.clear();
                    break;
                }
                if(bufSize<cReadBuffuer.getOffsetSize()){
                    //若最后剩下的不够一个帧头的长度，先调整长度
                    byte[] mByte =  new byte[bufSize];
                    buffer.readBytes(mByte,0,bufSize);
                    buffer.clear();
                    buffer.writeBytes(mByte);
                    break;
                }
                if(isFrameHead(buffer,cReadBuffuer)){
                    actualDataPacketParse(ctx,buffer,bufSize,cReadBuffuer);
                    break;
                }
            }

        }

    }
    /**
     * 帧头校验
     * @param buffer
     * @param cReadBuffuer
     * @return
     */
    public boolean isFrameHead(ByteBuf buffer,CurrentReadBuffer cReadBuffuer){
        int headSize = cReadBuffuer.getFrameHead().length;
        byte [] bf = new byte[headSize];
        buffer.readBytes(bf,0,headSize);
        if(Arrays.equals(bf,cReadBuffuer.getFrameHead())){
            return true;
        }
        buffer.readerIndex(buffer.readerIndex()-(headSize-1));
        return false;
    }
    private void completeParsePacket(ChannelHandlerContext ctx,CurrentReadBuffer cReadBuffer) throws IOException{
        //检查是否是心跳包,丢弃掉
        if(Arrays.equals(cReadBuffer.getBizCode(), CustomCommonCmd.HEART_BIZ_CODE_S)){
            LogUtils.getInstance(this.getClass()).info("检测到心跳包了");
            return;
        }
        BizBuffer bizBuffer = new BizBuffer(cReadBuffer.read());
        BeanHandler beanHandler = ClientBeanContainer.getBean((new String(cReadBuffer.getBizCode())).replaceAll("\u0000",""));
        if(beanHandler!=null){
            try {
                beanHandler.handler(ctx,bizBuffer);
            } catch (Exception e) {
                LogUtils.getInstance(this.getClass()).error("解码失败");
            }
        }

    }
}
