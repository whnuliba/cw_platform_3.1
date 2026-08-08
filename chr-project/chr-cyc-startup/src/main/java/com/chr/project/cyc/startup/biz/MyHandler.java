package com.chr.project.cyc.startup.biz;

import com.chr.tcp.hander.AbstractBizHandler;
import com.chr.tcp.hander.ResponseEntity;
import com.chr.tcp.ioc.BizBean;
import com.chr.tcp.protocol.BizBuffer;

import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;

/**
 * @Class MyHandler
 * @author: wanghao
 * @Date:2021/12/29 9:56
 * @Version 1.0
 */
@BizBean("POST")
public class MyHandler extends AbstractBizHandler {
    @Override
    protected Object bizHandler(BizBuffer bizBuffer) throws IOException {
		SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMddHHmmssSSS");
		String path = "D:\\temp\\server\\";
		String dst = path+Thread.currentThread().getName()+ UUID.randomUUID().toString()+dateFormat.format(new Date())+".txt";
		FileOutputStream s = new FileOutputStream(dst,true);
		s.write(bizBuffer.getSrc());
		s.write(("\n").getBytes());
		s.close();
		ResponseEntity responseEntity = new ResponseEntity(new String(bizBuffer.getSrc(),StandardCharsets.UTF_8),StandardCharsets.UTF_8);
		return responseEntity;
    }
}
