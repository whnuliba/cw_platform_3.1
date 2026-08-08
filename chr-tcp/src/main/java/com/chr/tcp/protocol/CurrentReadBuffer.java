package com.chr.tcp.protocol;
import com.chr.common.StringUtil;
import com.chr.common.utils.ByteUtils;
import com.chr.common.utils.CRCUtils;
import com.chr.common.utils.LogUtils;
import com.chr.tcp.hander.ByteStreamHandler;
import com.chr.tcp.hander.StreamHandler;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufAllocator;
import io.netty.buffer.UnpooledByteBufAllocator;

import java.io.*;
import java.nio.charset.Charset;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CurrentReadBuffer {
	public final static int BIZ_CODE_LEN = 0;
	//@Binary$--@
	public final static byte [] FILE_SEGMENT_HEAP = {0x40,0x42,0x69,0x6E,0x61,0x72,0x79,0x24,0x2D,0x2D,0X40};
	//@Inform$--@
	public final static byte [] TEXT_SEGMENT_HEAP = {0x40,0x49,0x6E,0x66,0x6F,0x72,0x6D,0x24,0x2D,0x2D,0X40};

	public byte [] frameHead=TEXT_SEGMENT_HEAP;
	public byte [] lengthArea = new byte[4];//长度域
	public byte [] cmdLength = new byte[4];
	//方向 0x0 c2s async 0x1 C2S sync  2 S2C sync 0x3 s2c async
	public byte [] dir={0x1};
	public byte [] checkCode = new byte[2];//CRC校验编码

	public byte [] bizCode = new byte[BIZ_CODE_LEN];//业务编码
	public byte [] data = new byte[0];


	//$$Binary\n\t\n\t\n\t
	public final static byte [] FILE_SEGMENT_FOOT = {0x24,0x24,0x42,0x69,0x6E,0x61,0x72,0x79,0xa,0xd,0xa,0xd};
	//$$Inform\n\t\n\t\n\t
	public final static byte [] TEXT_SEGMENT_FOOT = {0x24,0x24,0x49,0x6E,0x66,0x6F,0x72,0x6D,0xa,0xd,0xa,0xd};


	public byte [] footer = TEXT_SEGMENT_FOOT; //包尾
	private Charset character =Charset.forName("UTF-8");

	public Charset getCharacter() {
		return character;
	}

	public void setCharacter(Charset character) {
		this.character = character;
	}

	public byte[] getLengthArea() {
		return lengthArea;
	}

	public boolean frameHeadFlag = false;
	public boolean lengthAreaFlag = false;
	public boolean cmdLengthFlag = false;
	public boolean dirFlag = false;
	public boolean checkCodeFlag = false;
	public boolean bizCodeFlag = false;

	/**
	 * 判断是否是文件流，还需断点续传功能
	 */
	public boolean isFileStreamFlag = false;

	public boolean isErrorFooter = false;
	private PipedInputStream inputStream;
	private PipedOutputStream outputStream;
	private StreamHandler streamHandler;
	public int binarySize = 0;
	public void  addBinarySize(int size){
		this.binarySize+=size;
	}
	/**
	 * 文件是否接收完成
	 */
	public boolean isFileStreamReceiptCompleteFlag = true;
	public void clearFlag(){
		this.frameHeadFlag = false;
		this.lengthAreaFlag = false;
		this.cmdLengthFlag = false;
		this.dirFlag = false;
		this.checkCodeFlag = false;
		this.bizCodeFlag = false;
		this.isFileStreamFlag = false;
		this.binarySize = 0;
		this.isErrorFooter = false;
		this.streamHandler = null;
		this.isFileStreamReceiptCompleteFlag = true;
		if(inputStream!=null){
			try {
				inputStream.close();
				inputStream = null;
			} catch (IOException e) {
				inputStream = null;
			}
		}
		if(outputStream!=null){
			try {
				outputStream.close();
				outputStream = null;
			} catch (IOException e) {
				outputStream = null;
			}
		}
		if(this.streamHandler!=null){
			this.streamHandler.close(this);
			this.streamHandler = null;
		}

	}
	public boolean isHeadParse(){
		return 	this.frameHeadFlag &&
				this.lengthAreaFlag  &&
				this.cmdLengthFlag  &&
				this.dirFlag  &&
				this.checkCodeFlag  &&
				this.bizCodeFlag;
	}


	public void setLengthArea(byte[] lengthArea) {
		this.lengthArea = lengthArea;
	}

	/**
	 * 剩余要读取的长度
	 */
	private int dataLen=0;
	private int cmdLen =0;
	private byte direction;

	public byte[] getFooter() {
		return footer;
	}

	public int getOffsetSize(){

		return frameHead.length+lengthArea.length+cmdLength.length+dir.length+checkCode.length+bizCode.length;
	}

	public void setFooter(byte[] footer) {
		this.footer = footer;
	}

	public CurrentReadBuffer() {
	}

	public CurrentReadBuffer(byte[] bCode, byte[] data) {
		this.cmdLength = ByteUtils.int2Byte(bCode.length);
		this.bizCode = new byte[bCode.length];
		System.arraycopy(bCode, 0, this.bizCode, 0, bCode.length);
		this.data = data;
	}

	public static CurrentReadBuffer create(String bizCodeStr, String dataStr) throws Exception {
		return new CurrentReadBuffer( bizCodeStr,dataStr,null);
	}

	public static CurrentReadBuffer create(String bizCodeStr, String dataStr,Charset charset) throws Exception {
		return new CurrentReadBuffer( bizCodeStr,dataStr,charset);
	}

	public CurrentReadBuffer(String bizCodeStr, String dataStr) throws Exception {
		new CurrentReadBuffer( bizCodeStr,dataStr,null);
	}

	public CurrentReadBuffer(String bizCodeStr, String dataStr,Charset charset) throws Exception {
		if(charset ==null)
			charset = this.character;
		if(!StringUtil.isNoneEmpty(bizCodeStr) || !StringUtil.isNoneEmpty(dataStr))
			throw new Exception("传入数据不能为空");
		byte [] bcode = bizCodeStr.getBytes(charset);

		this.cmdLength = ByteUtils.int2Byte(bcode.length);
//        if(bcode.length>this.bizCode.length)
//        	throw new Exception("业务编码超出长度限制");
		this.bizCode = new byte[bcode.length];
		System.arraycopy(bcode, 0, this.bizCode, 0, bcode.length);
		this.data = dataStr.getBytes(charset);
	}

	public byte [] getPacketBytes(){
		int len =frameHead.length+lengthArea.length+cmdLength.length+dir.length+checkCode.length+bizCode.length+data.length+footer.length;
		ByteBuf buf= ByteBufAllocator.DEFAULT.buffer(len);
		buf.writeBytes(frameHead);
		buf.writeInt(data.length);
		buf.writeInt(bizCode.length);
		buf.writeBytes(dir);
		buf.writeBytes(getCalcCRCByte());
		buf.writeBytes(bizCode);
		buf.writeBytes(data);
		buf.writeBytes(footer);
		byte [] b = new byte[len];
		buf.readBytes(b);
		buf.release();
		return b;
	}

	public byte [] getCalcCRCByte(){
		int len =frameHead.length+lengthArea.length+cmdLength.length+dir.length+bizCode.length+data.length;
		ByteBuf buf= UnpooledByteBufAllocator.DEFAULT.directBuffer(len);
		buf.writeBytes(frameHead);
		buf.writeInt(data.length);
		buf.writeInt(bizCode.length);
		buf.writeBytes(dir);
		buf.writeBytes(bizCode);
		buf.writeBytes(data);
		byte [] b = new byte[len];
		buf.readBytes(b);
		buf.release();
		byte [] bt = CRCUtils.getCRC16(b);
		return bt;
	}

	//private byte [] bizCode;//业务编码

	/**
	 * 获取原始包长度
	 * @return
	 */
	public int getDataLen() {
		return dataLen;
	}

	public void setDataLen(int dataLen) {
		this.dataLen = dataLen;
	}

	public void push(byte [] bytes){
		//判断是否是文件流
		this.addBinarySize(bytes.length);
		if(!this.isFileStreamFlag){
			this.data = ByteUtils.getSourceBytes(data, bytes);
			return;
		}
		try {
//			if(this.inputStream==null){
//				this.inputStream=new PipedInputStream();
//			}
//			if(this.outputStream==null){
//				this.outputStream=new PipedOutputStream();
//				this.outputStream.connect(this.inputStream);
//			}
//			this.outputStream.write(bytes);
//			this.outputStream.flush();
			if(this.streamHandler==null){
				this.streamHandler = new ByteStreamHandler();
			}
//			streamHandler.createInputStream(this.inputStream);
			final  CurrentReadBuffer buffer = this;
			streamHandler.setReceiving(true);
			streamHandler.readBytes(buffer,bytes);
			if(!streamHandler.isReceiving()){
//				streamHandler.setReceiving(true);
//				streamHandler.readBytes(buffer,bytes);
//				ExecutorService executorService = Executors.newSingleThreadExecutor();
//				executorService.execute(new Runnable() {
//					@Override
//					public void run() {
//						streamHandler.readBytes(buffer);
//					}
//				});

			}
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}
	public byte [] read(){
		return this.data;
	}
	public void clearData(){
		this.frameHead=TEXT_SEGMENT_HEAP;
		this.lengthArea = new byte[4];//长度域
		this.cmdLength = new byte[4];
		this.dir=new byte[1];
		this.checkCode = new byte[2];//CRC校验编码
		this.bizCode = new byte[BIZ_CODE_LEN];//业务编码
		this.data=new byte[0];
		this.direction=0;
		this.cmdLen=0;
		this.dataLen=0;
		this.binarySize=0;
		this.footer=TEXT_SEGMENT_FOOT;

		clearFlag();
		setReadLen(0);
	}
	public int getReadLen(){
		return this.dataLen - this.binarySize;//this.data.length;
	}
	public void setReadLen(int len){
		this.dataLen = len;
	}
	public byte[] getFrameHead() {
		return frameHead;
	}
	public void setFrameHead(byte[] head) {
		this.frameHead = head;
	}
	public byte[] getCheckCode() {
		return checkCode;
	}
	public void setCheckCode(byte[] checkCode) {
		this.checkCode = checkCode;
	}
	public byte[] getBizCode() {
		return bizCode;
	}
	public void setBizCode(byte[] bizCode) {
		this.bizCode = bizCode;
	}

	public void pushBizCode(byte[] bizCode) {
		int l1 = this.bizCode.length;
		int l2 = bizCode.length;
		byte [] retBytes = new byte[l1+l2];
		System.arraycopy(this.bizCode, 0, retBytes, 0, l1);
		System.arraycopy(bizCode, 0, retBytes, l1, l2);
		this.bizCode = retBytes;
	}

	public int getCmdLen() {
		return cmdLen;
	}

	public void setCmdLen(int cmdLen) {
		this.cmdLen = cmdLen;
	}

	public byte getDirection() {
		return direction;
	}

	public void setDirection(byte direction) {
		this.direction = direction;
	}

	public byte[] getCmdLength() {
		return cmdLength;
	}

	public void setCmdLength(byte[] cmdLength) {
		cmdLength = new byte[4];
		System.arraycopy(cmdLength, 0, this.cmdLength, 0, cmdLength.length);
	}

	public byte[] getDir() {
		return dir;
	}

	public void setDir(byte[] dir) {
		this.dir = dir;
	}
	public byte [] getHeadAndData(int dataLen){
		int len =frameHead.length+lengthArea.length+cmdLength.length+dir.length+checkCode.length+bizCode.length+data.length;
		ByteBuf buf= ByteBufAllocator.DEFAULT.buffer(len);
		buf.writeBytes(frameHead);
		buf.writeInt(dataLen);
		buf.writeInt(bizCode.length);
		buf.writeBytes(dir);
		buf.writeBytes(getCalcCRCByte());
		buf.writeBytes(bizCode);
		buf.writeBytes(data);
		//buf.writeBytes(footer);
		byte [] b = new byte[len];
		buf.readBytes(b);
		buf.release();
		return b;
	}
	public byte [] getFoot二(){
		ByteBuf buf= ByteBufAllocator.DEFAULT.buffer(footer.length);
		buf.writeBytes(footer);
		byte [] b = new byte[footer.length];
		buf.readBytes(b);
		buf.release();
		return b;
	}
}
