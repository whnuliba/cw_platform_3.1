package com.chr.project.cyc.startup.client.biz;

import com.chr.tcp.hander.AbstractBizHandler;
import com.chr.tcp.ioc.BizBean;
import com.chr.tcp.protocol.BizBuffer;

import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;

/**
 * @Class ClientHandler
 * @author: wanghao
 * @Date:2021/12/29 14:19
 * @Version 1.0
 */
@BizBean("POST")
public class ClientHandler extends AbstractBizHandler {
    @Override
    protected Object bizHandler(BizBuffer bizBuffer) throws IOException {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMddHHmmssSSS");
        String path = "D:\\temp\\client\\";
        String dst = path+Thread.currentThread().getName()+ UUID.randomUUID().toString()+dateFormat.format(new Date())+".txt";
        FileOutputStream s = new FileOutputStream(dst,true);
        s.write(bizBuffer.getSrc());
        s.write(("\n").getBytes());
        s.close();
        return null;
    }
}
