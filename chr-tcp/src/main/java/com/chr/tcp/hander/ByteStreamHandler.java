package com.chr.tcp.hander;

import com.chr.tcp.protocol.CurrentReadBuffer;

import java.io.*;

/**
 * @Author: wanghao
 * @Description: ByteStreamHaner
 * @Date: Create in 14:32 2024/6/5
 * @Modified by: USER
 * @ProjectName: platform-4.0.0
 */
public class ByteStreamHandler implements StreamHandler {
    private InputStream inputStream;
    private OutputStream outputStream;
    private boolean isReceiving = false;
    @Override
    public void createInputStream(InputStream inputStream) {
        this.inputStream = inputStream;
    }

    @Override
    public void readBytes(CurrentReadBuffer buffer,byte [] buf) {
        try {
            if(this.outputStream==null){
                String path = "D:\\temp\\var\\test.pdf";
                File file = new File(path);
                if(!file.exists()){
                    file.createNewFile();
                }
                FileOutputStream fileOutputStream = new FileOutputStream(path);
                this.outputStream = fileOutputStream;
            }
            this.outputStream.write(buf);
            this.outputStream.flush();
//            while (true){
//                int hasRead = this.inputStream.read();
//                if(hasRead==-1)
//                    break;
//                byte [] bytes = new byte[hasRead];
//                this.inputStream.read(bytes);
//                this.outputStream.write(bytes);
//            }

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void close(CurrentReadBuffer buffer) {
        this.isReceiving=false;
        if(this.inputStream!=null){
            try {
                this.inputStream.close();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        if(this.outputStream!=null){
            try {
                this.inputStream.close();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    @Override
    public void setReceiving(boolean f) {
        this.isReceiving=f;
    }

    @Override
    public boolean isReceiving() {
        return this.isReceiving;
    }
}
