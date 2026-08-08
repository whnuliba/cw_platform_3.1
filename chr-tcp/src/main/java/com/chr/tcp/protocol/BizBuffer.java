package com.chr.tcp.protocol;

import com.chr.tcp.server.ClientChannelContext;

import java.nio.charset.Charset;

/**
 * @Class BizBuffer
 * @author: wanghao
 * @Date:2021/12/29 8:13
 * @Version 1.0
 */
public class BizBuffer {
    private ClientChannelContext context;
    private byte[] CMD;

    public byte[] getCMD() {
        return CMD;
    }

    public void setCMD(byte[] CMD) {
        this.CMD = CMD;
    }

    private Charset character =Charset.forName("UTF-8");
    private byte [] src;

    public byte[] getSrc() {
        return src;
    }

    public void setSrc(byte[] src) {
        this.src = src;
    }

    public Charset getCharacter() {
        return character;
    }

    public void setCharacter(Charset character) {
        this.character = character;
    }

    public BizBuffer(byte[] src) {
        this.src = src;
    }

    public BizBuffer(Charset character, byte[] src) {
        this.character = character;
        this.src = src;
    }

    public BizBuffer() {
    }

    public ClientChannelContext getContext() {
        return context;
    }

    public void setContext(ClientChannelContext context) {
        this.context = context;
    }
}
