package com.chr.tcp.server;

import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;

import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @Author: wanghao
 * @Description: ClientChannelHolder
 * @Date: Create in 18:33 2024/5/30
 * @Modified by: USER
 * @ProjectName: platform-4.0.0
 */
public class ClientChannelHolder {
    private static Map<String, ClientChannelContext> channelHandlerContextMap = new ConcurrentHashMap();
    //private static Map<String, ChannelHandlerContext> channelContextByIPMap = new ConcurrentHashMap();

    private static String ipAddress(ChannelHandlerContext context){
        InetSocketAddress socketAddress = (InetSocketAddress)context.channel().remoteAddress();
        String ip = socketAddress.getAddress().getHostAddress();
        String IP_PORT = ip;
        return IP_PORT;
    }
    private static Integer port(ChannelHandlerContext context){
        InetSocketAddress socketAddress = (InetSocketAddress)context.channel().remoteAddress();
        int port= socketAddress.getPort();
        return port;
    }
    public static void add(ChannelHandlerContext context){
        // channelContextByIPMap.put(ipAddress(context),context);
        MyGenericFutureListener myGenericFutureListener = new MyGenericFutureListener();
        ClientChannelContext clientChannelContext =new ClientChannelContext(context);
        clientChannelContext.setMyGenericFutureListener(myGenericFutureListener);
        channelHandlerContextMap.put(context.channel().id().asLongText(),clientChannelContext);
    }
    public static  ClientChannelContext get(String channelId){
        if(channelHandlerContextMap.containsKey(channelId))
            return channelHandlerContextMap.get(channelId);
        return null;
    }
    public static  ClientChannelContext get(ChannelHandlerContext context){
        String id = context.channel().id().asLongText();
        return get(id);
    }
    public static  ClientChannelContext getByIp(ChannelHandlerContext context){
        String id = context.channel().id().asLongText();
        return get(id);
    }
    public static ClientChannelContext remove(String channelId){
        return  channelHandlerContextMap.remove(channelId);
    }
    public  static ClientChannelContext remove(ChannelHandlerContext channel){
        String id = channel.channel().id().asLongText();
        return remove(id);
    }
    public static Map<String, ClientChannelContext> all(){
        return channelHandlerContextMap;
    }
    public static List<ClientRegisterInfo> getClients(){
        List<ClientRegisterInfo> clients = new ArrayList<>();
        channelHandlerContextMap.forEach((k,v)->{
            ChannelHandlerContext context = v.getChannelHandlerContext();
            Channel channel = context.channel();
            clients.add(new ClientRegisterInfo(ipAddress(context),port(context),k,v));
        });
        return clients;
    }
    public static ClientChannelContext getByIpAndPort(String ip,Integer port){
        Iterator<Map.Entry<String, ClientChannelContext>> iterator = channelHandlerContextMap.entrySet().iterator();
        while (iterator.hasNext()){
            ClientChannelContext context = iterator.next().getValue();
            ChannelHandlerContext handlerContext = context.getChannelHandlerContext();
            Channel channel = context.getChannelHandlerContext().channel();
            if(ipAddress(handlerContext).equals(ip) && port(handlerContext).equals(port)){
                return context;
            }
        }
        return null;
    }

    public static ClientChannelContext getClientChannel(ChannelHandlerContext context){
        String ip = ipAddress(context);
        Integer port =port(context);
        return getByIpAndPort(ip,port);
    }
}
