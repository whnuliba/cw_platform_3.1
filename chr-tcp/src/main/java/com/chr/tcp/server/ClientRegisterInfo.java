package com.chr.tcp.server;

/**
 * @Author: wanghao
 * @Description: ClientRegisterInfo
 * @Date: Create in 11:03 2024/5/31
 * @Modified by: USER
 * @ProjectName: platform-4.0.0
 */
public class ClientRegisterInfo {
    private String ipAddress;
    private Integer port;
    private String id;
    private ClientChannelContext context;

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public Integer getPort() {
        return port;
    }

    public void setPort(Integer port) {
        this.port = port;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public ClientChannelContext getContext() {
        return context;
    }

    public void setContext(ClientChannelContext context) {
        this.context = context;
    }

    public ClientRegisterInfo(String ipAddress, Integer port, String id, ClientChannelContext context) {
        this.ipAddress = ipAddress;
        this.port = port;
        this.id = id;
        this.context = context;
    }
}
