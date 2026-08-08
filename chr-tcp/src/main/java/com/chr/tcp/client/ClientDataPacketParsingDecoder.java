package com.chr.tcp.client;
import com.alibaba.fastjson.JSON;
import com.chr.common.result.Result;
import com.chr.common.utils.ByteUtils;
import com.chr.common.utils.LogUtils;
import com.chr.tcp.hander.BeanHandler;
import com.chr.tcp.heart.CustomCommonCmd;
import com.chr.tcp.ioc.BeanContainer;
import com.chr.tcp.protocol.BizBuffer;
import com.chr.tcp.protocol.CurrentReadBuffer;
import com.chr.tcp.server.ClientChannelHolder;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelId;
import io.netty.handler.codec.ByteToMessageDecoder;
import io.netty.handler.timeout.IdleStateEvent;

import java.io.IOException;
import java.nio.charset.Charset;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CountDownLatch;

/**
 * @Class ClientDataPacketParseingDecoder
 * @author: wanghao
 * @Date:2021/12/29 14:22
 * @Version 1.0
 */
public class ClientDataPacketParsingDecoder extends ByteToMessageDecoder {
    private  CountDownLatch countDownLatch;
    private BizBuffer bizBuffer;

    private String charset;
    public ClientDataPacketParsingDecoder(String charset){
        this.charset = charset;
    }
    public ClientDataPacketParsingDecoder(CountDownLatch countDownLatch) {
        this.countDownLatch = countDownLatch;
    }

    public ClientDataPacketParsingDecoder() {
        this.charset = Charset.defaultCharset().name();
    }

    public CountDownLatch getCountDownLatch() {
        return countDownLatch;
    }

    public void setCountDownLatch(CountDownLatch countDownLatch) {
        this.countDownLatch = countDownLatch;
    }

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
        //LogUtils.getInstance(this.getClass()).info("---READER_IDLE---");
    }
    protected void handleWriterIdle(ChannelHandlerContext ctx) {
        //LogUtils.getInstance(this.getClass()).info("---WRITER_IDLE---");
    }
    protected void handleAllIdle(ChannelHandlerContext ctx) {
        //LogUtils.getInstance(this.getClass()).info("---ALL_IDLE---");
        //CustomCommonCmd.sengHeartC(ctx);
    }

    /**
     * 当出现报文解析错误时可以重新开始解析，直到解析到数据帧头
     * @param ctx
     * @param buffer
     * @param cBuffer
     * @return
     */
    private boolean checkHasFrame(ChannelHandlerContext ctx,ByteBuf buffer,CurrentReadBuffer cBuffer){
        //若包解析完成，发现解析不了包尾，说明已经丢包，需要丢弃额外的数据帧，直到新的包头出现
        boolean findFrame=false;
        while (buffer.readableBytes()>=cBuffer.frameHead.length && cBuffer.isErrorFooter){
            int headSize = cBuffer.getFrameHead().length;
            byte [] bf = new byte[headSize];
            buffer.readBytes(bf,0,headSize);
            if(Arrays.equals(bf,CurrentReadBuffer.TEXT_SEGMENT_HEAP) || Arrays.equals(bf,CurrentReadBuffer.FILE_SEGMENT_HEAP)){
                //重新调整尺寸
                cBuffer.isErrorFooter=false;
                buffer.readerIndex(buffer.readerIndex()-headSize);
                parseHeadFrame(ctx,buffer,cBuffer);
                findFrame = true;
                break;
            }else{
                //往前移动一个字节
                buffer.readerIndex(buffer.readerIndex()-(headSize-1));
            }
        }
        return findFrame;
    }

    /**
     * 判断数据是否以帧头开始，帧头开始的需要重置缓存区
     * @param ctx
     * @param buffer
     * @param cBuffer
     * @return
     */
    private boolean checkFrameHeadBegin(ChannelHandlerContext ctx, ByteBuf buffer,CurrentReadBuffer cBuffer){
        //判断是否已经解析
        boolean isHasFrame = false;
        if(buffer.readableBytes()>=cBuffer.frameHead.length && cBuffer.frameHeadFlag){
            int headSize = cBuffer.getFrameHead().length;
            byte [] bf = new byte[headSize];
            buffer.readBytes(bf,0,headSize);
            if(Arrays.equals(bf,CurrentReadBuffer.FILE_SEGMENT_HEAP) || Arrays.equals(bf,CurrentReadBuffer.TEXT_SEGMENT_HEAP)){
                cBuffer.clearData();
                isHasFrame = true;
            }
            buffer.readerIndex(buffer.readerIndex()-headSize);
        }
        return isHasFrame;
    }
    private void ExecParse(ChannelHandlerContext ctx, ByteBuf buffer,CurrentReadBuffer cBuffuer) {

        try {
            ByteBuf buf = buffer;
            // 判断是否存在错误的数据帧
            if(cBuffuer.isErrorFooter){
                checkHasFrame(ctx,buffer,cBuffuer);
                return;
            }
            //检查是否存在文件头，纹在文件头需要重置缓冲区
            checkFrameHeadBegin(ctx,buffer,cBuffuer);
            if(!cBuffuer.isHeadParse()){
                parseHeadFrame(ctx,buf,cBuffuer);
            } else{
                parseDataFrame(ctx,buf,cBuffuer);
            }
        }catch (Exception ex){
            cBuffuer.clearData();
            cBuffuer.clearFlag();
            cBuffuer.setReadLen(0);
            ParsingPacketChannel.flushBuffer(ctx.channel().id().asLongText());
        }
    }
    /**
     * CRC校验部分
     * @param cReadBuffer
     * @return
     */
    private boolean CRCCheck(CurrentReadBuffer cReadBuffer){
        byte [] crc = cReadBuffer.getCalcCRCByte();
        return Arrays.equals(cReadBuffer.getCheckCode(), crc);
    }
    /**
     * 缓冲区剩余的数据量刚好能组成一个完成的数据包
     * @param ctx
     * @param buffer 缓冲区
     * @param cReadBuffer 当前解析的业务缓冲区
     * @throws IOException
     */
    private void bufferHasMargin(ChannelHandlerContext ctx,ByteBuf buffer,CurrentReadBuffer cReadBuffer) {

        //int size = !isHead?dataOffsetSize+ cReadBuffer.getOffsetSize()+cReadBuffer.read().length:dataOffsetSize;
        //有限判断数据长度和包长是否已经一致了
        if(cReadBuffer.getDataLen() ==cReadBuffer.read().length){
            //说明就只要包尾没有判断了
            int footerSize = buffer.readableBytes();
            //包尾还未准备好
            if(footerSize<cReadBuffer.getFooter().length)
                return;
            byte [] foot = new byte[cReadBuffer.getFooter().length];
            buffer.readBytes(foot,0,cReadBuffer.getFooter().length);
            if(isFooter(ctx,buffer,foot,cReadBuffer)){
                completeParse(ctx,buffer,cReadBuffer);
                return;
            }

        }
        //剩余需要解析的数据
        int residue = cReadBuffer.getDataLen()-cReadBuffer.binarySize;
        byte [] dataBuf = new byte[residue];
        buffer.readBytes(dataBuf,0,residue);
        cReadBuffer.push(dataBuf);
//        if(!isHead && dataOffsetSize==currentDataLen)
//            return;
//        if(isHead && (dataOffsetSize-cReadBuffer.getOffsetSize())==currentDataLen)
//            return;
        //判断是否有收到包尾
        int packetFooterLen =buffer.readableBytes();
        if(packetFooterLen>=cReadBuffer.getFooter().length){
            //再次解析包尾
            byte [] foot = new byte[cReadBuffer.getFooter().length];
            buffer.readBytes(foot,0,cReadBuffer.getFooter().length);
            if(isFooter(ctx,buffer,foot,cReadBuffer)){
                completeParse(ctx,buffer,cReadBuffer);
                return;
            }
        }else{
            //包尾还没有收完
            //把没有解析的数据，重新放回buffer,调整buf
            byte [] notRead = new byte[buffer.readableBytes()];
            buffer.readBytes(notRead);
            buffer.clear();
            buffer.writeBytes(notRead);
        }

    }

    private void completeParse(ChannelHandlerContext ctx,ByteBuf buffer,CurrentReadBuffer cReadBuffer) {
        if(cReadBuffer.isFileStreamFlag){
            //文件不需要做CRC
            cReadBuffer.isFileStreamReceiptCompleteFlag=true;
            cReadBuffer.clearData();
            cReadBuffer.setReadLen(0);
            ParsingPacketChannel.flushBuffer(ctx.channel().id().asLongText());
            int len = buffer.readableBytes();
            if(len>0){
                //启动第二次第二次解析
                if(len>=cReadBuffer.getOffsetSize())
                    parseHeadFrame(ctx,buffer,cReadBuffer);
                else {
                    //重置
                    byte [] notRead = new byte[buffer.readableBytes()];
                    buffer.readBytes(notRead);
                    buffer.clear();
                    buffer.writeBytes(notRead);
                }
            }
            return;
        }
        if(CRCCheck(cReadBuffer)){
            completeParsePacket(ctx,cReadBuffer);
            cReadBuffer.clearData();
            cReadBuffer.setReadLen(0);
            ParsingPacketChannel.flushBuffer(ctx.channel().id().asLongText());
            //把没有解析的数据，重新放回buffer
            int len = buffer.readableBytes();
            if(len>0){
                //启动第二次第二次解析
                if(len>=cReadBuffer.getOffsetSize())
                    parseHeadFrame(ctx,buffer,cReadBuffer);
                else {
                    //重置
                    byte [] notRead = new byte[buffer.readableBytes()];
                    buffer.readBytes(notRead);
                    buffer.clear();
                    buffer.writeBytes(notRead);
                }
            }
            return;
        }
        //CRC校验不通过
        cReadBuffer.clearData();
        cReadBuffer.setReadLen(0);
        ParsingPacketChannel.flushBuffer(ctx.channel().id().asLongText());
        //相应客户端事件
        //TODO
    }
    private boolean isFooter(ChannelHandlerContext ctx,ByteBuf byteBuf,byte [] src ,CurrentReadBuffer cReadBuffer){
        if(Arrays.equals(src,CurrentReadBuffer.TEXT_SEGMENT_FOOT) || Arrays.equals(src,CurrentReadBuffer.FILE_SEGMENT_FOOT))
            return true;
        //清空数据，校验不通过
        if(Arrays.equals(cReadBuffer.frameHead,CurrentReadBuffer.FILE_SEGMENT_HEAP) && cReadBuffer.getDataLen()!=cReadBuffer.binarySize){
            byteBuf.readerIndex(byteBuf.readerIndex()-(cReadBuffer.getFooter().length-1));
        }else{
            cReadBuffer.clearData();
            cReadBuffer.isErrorFooter=true;
            checkHasFrame(ctx,byteBuf,cReadBuffer);
        }
        return false;
    }
    private boolean actualDataPacketParse(ChannelHandlerContext ctx,ByteBuf buffer,CurrentReadBuffer cReadBuffer) {

        if(buffer.readableBytes()>=cReadBuffer.frameHead.length && !cReadBuffer.frameHeadFlag  ){
            int headSize = cReadBuffer.getFrameHead().length;
            byte [] bf = new byte[headSize];
            buffer.readBytes(bf,0,headSize);
            if(Arrays.equals(bf,cReadBuffer.TEXT_SEGMENT_HEAP)){
                cReadBuffer.clearData();//先清空所有数据
                cReadBuffer.frameHeadFlag = true;
                cReadBuffer.frameHead=bf;
            } else if (Arrays.equals(bf,cReadBuffer.FILE_SEGMENT_HEAP)) {
                cReadBuffer.clearData();//先清空所有数据
                cReadBuffer.frameHeadFlag = true;
                cReadBuffer.frameHead=bf;
                cReadBuffer.isFileStreamFlag=true;
                cReadBuffer.isFileStreamReceiptCompleteFlag=false;
            } else{
                buffer.readerIndex(buffer.readerIndex()-(headSize-1));
                return false;
            }

        }
        if(!cReadBuffer.frameHeadFlag) return false;


        if(buffer.readableBytes()>=cReadBuffer.lengthArea.length && !cReadBuffer.lengthAreaFlag  ) {
            int dataLen = buffer.readInt();
            cReadBuffer.setReadLen(dataLen);
            cReadBuffer.lengthAreaFlag = true;
        }
        if(!cReadBuffer.lengthAreaFlag) return false;
        if(buffer.readableBytes()>=cReadBuffer.cmdLength.length && !cReadBuffer.cmdLengthFlag  ){
            byte [] dataCmdLen = new byte[cReadBuffer.cmdLength.length];
            buffer.readBytes(dataCmdLen,0,cReadBuffer.cmdLength.length);
            cReadBuffer.cmdLength = dataCmdLen;
            cReadBuffer.setCmdLen(ByteUtils.byte2Int(dataCmdLen));
            cReadBuffer.cmdLengthFlag = true;
        }
        if(!cReadBuffer.cmdLengthFlag) return false;
        if(buffer.readableBytes()>=cReadBuffer.dir.length && !cReadBuffer.dirFlag  ){
            byte dir = buffer.readByte();
            cReadBuffer.setDirection(dir);
            byte [] b = {dir};
            cReadBuffer.setDir(b);
            cReadBuffer.dirFlag = true;
        }

        if(!cReadBuffer.dirFlag) return false;
        //cReadBuffer.set
        //校验码和业务码
        if(buffer.readableBytes()>=cReadBuffer.checkCode.length && !cReadBuffer.checkCodeFlag  ) {
            byte[] checkCode = new byte[cReadBuffer.getCheckCode().length];
            buffer.readBytes(checkCode,0,cReadBuffer.getCheckCode().length);
            cReadBuffer.setCheckCode(checkCode);
            cReadBuffer.checkCodeFlag = true;
        }
        if(!cReadBuffer.checkCodeFlag) return false;
        //校验码和业务码
        //处理业务编码
        if(!cReadBuffer.bizCodeFlag){
            //剩余未解析的数据尺寸
            int residueBizCodeSize = cReadBuffer.getCmdLen()-cReadBuffer.bizCode.length;
            if(buffer.readableBytes()>=residueBizCodeSize){
                byte[] bizCode = new byte[cReadBuffer.getCmdLen()];
                buffer.readBytes(bizCode,0,residueBizCodeSize);
                cReadBuffer.pushBizCode(bizCode);
                cReadBuffer.bizCodeFlag = true;
            }else{
                int rbs = buffer.readableBytes();
                byte[] bizCode = new byte[rbs];
                buffer.readBytes(bizCode,0,rbs);
                cReadBuffer.pushBizCode(bizCode);
                return false;
            }
        }
//        if(buffer.readableBytes()>=cReadBuffer.getCmdLen() && !cReadBuffer.bizCodeFlag  ) {
//            byte[] bizCode = new byte[cReadBuffer.getCmdLen()];
//            buffer.readBytes(bizCode,0,cReadBuffer.getCmdLen());
//            cReadBuffer.setBizCode(bizCode);
//            cReadBuffer.bizCodeFlag = true;
//        }else{
//            return false;
//        }
        int dataOffsetSize = buffer.readableBytes();
        if(dataOffsetSize==0)
            return false;
        if(cReadBuffer.getDataLen()>dataOffsetSize){
            byte [] dataBuf = new byte[dataOffsetSize];
            buffer.readBytes(dataBuf);
            cReadBuffer.push(dataBuf);
        }else{
            //这里需要判断包尾是否满足了
            bufferHasMargin(ctx,buffer,cReadBuffer);
        }
        return true;
    }

    private void parseDataFrame(ChannelHandlerContext ctx,ByteBuf buffer,CurrentReadBuffer cReadBuffer){
        int bufferSize = buffer.readableBytes();
        int dataLen = cReadBuffer.getReadLen();
        int currentDataLen = dataLen;//-cReadBuffer.read().length;
        if(currentDataLen>bufferSize){
            byte [] dataBuf = new byte[bufferSize];
            buffer.readBytes(dataBuf);
            cReadBuffer.push(dataBuf);
        }else{
            bufferHasMargin(ctx,buffer,cReadBuffer);
        }
    }

    private void parseHeadFrame(ChannelHandlerContext ctx,ByteBuf buffer,CurrentReadBuffer cReadBuffer) {
        actualDataPacketParse(ctx,buffer,cReadBuffer);
    }
    private void completeParsePacket(ChannelHandlerContext ctx,CurrentReadBuffer cReadBuffer){
        //检查是否是心跳包,丢弃掉
        if(Arrays.equals(cReadBuffer.getBizCode(), CustomCommonCmd.HEART_BIZ_CODE_S)){
            LogUtils.getInstance(this.getClass()).info("检测到心跳包了");
            return;
        }
        if(Arrays.equals(cReadBuffer.getBizCode(), CustomCommonCmd.RECEIPT_DATA_CMD.getBytes())
                || Arrays.equals(cReadBuffer.getBizCode(), CustomCommonCmd.RECEIPT_DATA_SYNC_CMD.getBytes())){
            // TODO 客户端主动发送请求的处理指令
            BizBuffer bizBuffer = new BizBuffer(cReadBuffer.read());
            bizBuffer.setCMD(cReadBuffer.getBizCode());
            bizBuffer.setCharacter(Charset.forName(charset));
            //bizBuffer.setContext(ClientChannelHolder.get(ctx));
            BeanHandler beanHandler = BeanContainer.getBean((new String(cReadBuffer.getBizCode(), Charset.forName("UTF-8"))).replaceAll("\u0000",""));
            if(beanHandler!=null){
                try {
                    beanHandler.handler(ctx,bizBuffer);
                } catch (Exception e) {
                    LogUtils.getInstance(this.getClass()).error("解码失败"+e.getMessage());
                }
            }else {
                //若没有找到指定的编码则直接返回
                CurrentReadBuffer buf = null;
                try {
                    buf = new CurrentReadBuffer(new String(cReadBuffer.getBizCode(), Charset.forName("UTF-8")), JSON.toJSONString(Result.ok(false,"error bizCode or BizCode not found",null)),Charset.forName("UTF-8"));
                } catch (Exception exception) {
                    exception.printStackTrace();
                }
                ctx.writeAndFlush(Unpooled.copiedBuffer(buf.getPacketBytes()));
            }
        }else{
            bizBuffer = new BizBuffer(cReadBuffer.read());
            countDownLatch.countDown();
        }

    }
    public  BizBuffer getResponse() {
        if(this.bizBuffer==null ||this.bizBuffer.getSrc()==null)
            return null;
        if(this.bizBuffer.getSrc().length==0)
            return this.bizBuffer;
        //读取完后清空数组
        BizBuffer buf = new BizBuffer();
        buf.setCharacter(this.bizBuffer.getCharacter());
        buf.setSrc(this.bizBuffer.getSrc());
        this.bizBuffer.setSrc(new byte[0]);
        return buf;
    }
}
