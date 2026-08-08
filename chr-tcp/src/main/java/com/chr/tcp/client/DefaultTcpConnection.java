package com.chr.tcp.client;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;


import com.chr.common.utils.LogUtils;
import com.chr.tcp.hander.ClientIdleStateHandler;
import com.chr.tcp.protocol.BizBuffer;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.codec.MessageToByteEncoder;
import io.netty.handler.timeout.IdleStateHandler;

public class DefaultTcpConnection implements TcpConnection {
	private ClientDataPacketParsingDecoder handler;
	private MessageToByteEncoder<? extends RequsetEntity> encode;
	private CountDownLatch countDownLatch;//只能使用一次，不合适
	private String ip;
	private Integer port;
	private Bootstrap bootstrap;
	private EventLoopGroup group;
	private ChannelFuture future;
	private int timeout = 6000;
	private Channel channel;
	public boolean isClose = true;
	public boolean available = false;
	private Semaphore semaphore = new Semaphore(1);//采用有型号量

	public DefaultTcpConnection() {}
	public DefaultTcpConnection(String ip,Integer port,MessageToByteEncoder<? extends RequsetEntity> encode,CountDownLatch countDownLatch) {
		this.encode = encode;
		this.countDownLatch = countDownLatch;
		this.ip = ip;
		this.port = port;
	}

	public DefaultTcpConnection(String ip,Integer port) {
		this.encode =  new TcpRequestByteEncoder();
		this.countDownLatch = new CountDownLatch(1);
		this.ip = ip;
		this.port = port;
	}

	public DefaultTcpConnection(String ip,Integer port,int timeout) {
		this.encode =  new TcpRequestByteEncoder();
		this.countDownLatch = new CountDownLatch(1);
		this.ip = ip;
		this.port = port;
		this.timeout =timeout;
	}

	public static TcpConnection connect(String ip,Integer port) throws InterruptedException{
		MessageToByteEncoder <? extends RequsetEntity> encode= new TcpRequestByteEncoder();
		//CountDownLatch countDownLatch =new CountDownLatch(1);
		return connect(ip,port,encode,null);
	}
	public static TcpConnection connect(String ip,Integer port,MessageToByteEncoder<? extends RequsetEntity> encode,CountDownLatch countDownLatch) throws InterruptedException{
		DefaultTcpConnection connection = new DefaultTcpConnection(ip,port,encode,null);
		connection.handler = new ClientDataPacketParsingDecoder();
		connection.group = new NioEventLoopGroup();
		connection.bootstrap = new Bootstrap();
		connection.bootstrap.group(connection.group)
				.channel(NioSocketChannel.class)
				.option(ChannelOption.TCP_NODELAY, true)
				.option(ChannelOption.CONNECT_TIMEOUT_MILLIS,5000)
				.handler(new ChannelInitializer<SocketChannel>() {
					@Override
					public void initChannel(SocketChannel ch) throws Exception {
						ch.pipeline().addLast(new ClientIdleStateHandler(0, 0, 5,connection));
						ch.pipeline().addLast(connection.handler);
						ch.pipeline().addLast(connection.encode);
					}
				});
		doConnect(connection);
		return connection;
	}

	/**
	 * 重新建立连接
	 * @param connection
	 * @throws InterruptedException
	 */
	protected static void doConnect(DefaultTcpConnection connection) throws InterruptedException {
		if (connection.channel != null && connection.channel.isActive()) {
			return ;
		}
		try {
			connection.future =	connection.bootstrap.connect(connection.ip, connection.port).sync().addListener(new ChannelFutureListener() {
				public void operationComplete(ChannelFuture futureListener) throws Exception {
					if (futureListener.isSuccess()) {
						connection.channel = futureListener.channel();
						connection.available=true;
						connection.isClose =false;
						LogUtils.getInstance(this.getClass()).info("Connect to server successfully!");
					} else {
						LogUtils.getInstance(this.getClass()).error("Failed to connect to server, try connect after 10s");
						futureListener.channel().eventLoop().schedule(new Runnable() {
							@Override
							public void run()  {
								try {
									doConnect(connection);
								} catch (InterruptedException e) {
									connection.available=false;
									connection.isClose =true;

									LogUtils.getInstance(this.getClass()).error("Failed to connect to server",e);
								}
							}
						}, 10, TimeUnit.SECONDS);
					}
				}
			});
		}catch (Exception ex){
			connection.future = null;
			connection.available=false;
			connection.isClose =true;
			throw new InterruptedException(ex.getMessage());
		}

	}
	@Override
	public void close() {
		group.shutdownGracefully();
	}

	@Override
	public boolean isClose() {
		return isClose;
	}

	@Override
	public boolean available() {
		return available;
	}

	@Override
	public synchronized BizBuffer send(RequsetEntity requsetEntity) throws InterruptedException {
		if(handler.getCountDownLatch() !=null && handler.getCountDownLatch().getCount()>0)
			return null;
		handler.setCountDownLatch(new CountDownLatch(1));
		future.channel().writeAndFlush(requsetEntity).addListener(new ChannelFutureListener() {
			@Override
			public void operationComplete(ChannelFuture channelFuture) throws Exception {
				//System.out.println(channelFuture);
			}
		});
		handler.getCountDownLatch().await(timeout,TimeUnit.MILLISECONDS);
		if(handler.getCountDownLatch()!=null){
			CountDownLatch downLatch = handler.getCountDownLatch();
			if(downLatch.getCount()>0){
				downLatch.countDown();
				throw new RuntimeException("wait time out");
			}
		}
		return handler.getResponse();
	}
	@Override
	public TcpConnection connect() throws InterruptedException {
		return connect(ip,port,encode,countDownLatch);
	}
	@Override
	public  BizBuffer send(Object data, Object bizCode) throws InterruptedException {
		RequsetEntity entity  =new  RequsetEntity(data,bizCode);
		return send(entity);
	}

	@Override
	public ChannelFuture sendAsync(Object data, Object bizCode) {
		RequsetEntity entity  =new  RequsetEntity(data,bizCode);
		return future.channel().writeAndFlush(entity).addListener(new ChannelFutureListener() {
			@Override
			public void operationComplete(ChannelFuture channelFuture) throws Exception {
				//System.out.println(channelFuture);
			}
		});
	}

	@Override
	public ChannelFuture sendAsync(Object data, Object bizCode, Function function) {
		RequsetEntity entity  =new  RequsetEntity(data,bizCode);
		return future.channel().writeAndFlush(entity).addListener(new ChannelFutureListener() {
			@Override
			public void operationComplete(ChannelFuture channelFuture) throws Exception {
				function.apply(channelFuture);
			}
		});
	}

}
