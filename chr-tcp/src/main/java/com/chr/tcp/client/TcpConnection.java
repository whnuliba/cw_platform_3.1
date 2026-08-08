package com.chr.tcp.client;

import com.chr.tcp.protocol.BizBuffer;
import io.netty.channel.ChannelFuture;

import java.util.function.Function;

public interface TcpConnection {
	TcpConnection connect()  throws InterruptedException;
	void close();
	boolean isClose();
	boolean available();
	BizBuffer send(RequsetEntity requsetEntity) throws InterruptedException;
	BizBuffer send(Object data,Object bizCode) throws InterruptedException;
	ChannelFuture sendAsync(Object data,Object bizCode);
	public ChannelFuture sendAsync(Object data, Object bizCode, Function function);
}
