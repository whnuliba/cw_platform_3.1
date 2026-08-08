package com.chr.tcp.hander;

import com.chr.tcp.protocol.CurrentReadBuffer;

import java.io.InputStream;

/**
 * @Author: wanghao
 * @Description: StreamHaner
 * @Date: Create in 14:31 2024/6/5
 * @Modified by: USER
 * @ProjectName: platform-4.0.0
 */
public interface StreamHandler {
    void createInputStream(InputStream inputStream);
    void readBytes(CurrentReadBuffer buffer,byte [] bytes);
    void close(CurrentReadBuffer buffer);
    void setReceiving(boolean f);
    boolean isReceiving();

}
