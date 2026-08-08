package com.chr.task.controller;

import com.alibaba.fastjson.JSON;
import com.chr.common.Request;
import com.chr.common.result.ResponseEntity;
import com.chr.schedule.dto.DemoEntity;
import com.chr.tcp.client.DefaultTcpConnection;
import com.chr.tcp.client.TcpConnection;
import com.chr.tcp.protocol.BizBuffer;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.UnsupportedEncodingException;

/**
 * @Class TcpController
 * @author: wanghao
 * @Date:2022/9/30 8:35
 * @Version 1.0
 */
@RestController
@RequestMapping("task-demo")
public class TcpController {
    @PostMapping("guest/sendSocket")
    public ResponseEntity demo(@RequestBody Request<DemoEntity> data){
        TcpConnection connection = null;
        try {
            String json = "{\n" +
                    "    \"data\": {\n" +
                    "        \"scheduleCode\": \"11\",\n" +
                    "        \"scheduleName\": \"22\",\n" +
                    "        \"scheduleGrpCode\": \"33\",\n" +
                    "        \"cron\": \"44\",\n" +
                    "        \"class\": 55,\n" +
                    "        \"table\": [\n" +
                    "            {\n" +
                    "                \"userName\": \"wanghao01\",\n" +
                    "                \"age\": 30,\n" +
                    "                \"sex\": 2,\n" +
                    "                \"id\": \"111\"\n" +
                    "            },\n" +
                    "            {\n" +
                    "                \"userName\": \"wanghao02\",\n" +
                    "                \"age\": 30,\n" +
                    "                \"sex\": 2,\n" +
                    "                \"id\": \"222\"\n" +
                    "            },\n" +
                    "            {\n" +
                    "                \"userName\": \"wanghao03\",\n" +
                    "                \"age\": 30,\n" +
                    "                \"sex\": 2,\n" +
                    "                \"id\": \"333\"\n" +
                    "            },\n" +
                    "            {\n" +
                    "                \"userName\": \"wanghao04\",\n" +
                    "                \"age\": 30,\n" +
                    "                \"sex\": 2,\n" +
                    "                \"id\": \"444\"\n" +
                    "            },\n" +
                    "            {\n" +
                    "                \"userName\": \"wanghao05\",\n" +
                    "                \"age\": 30,\n" +
                    "                \"sex\": 2,\n" +
                    "                \"id\": \"555\"\n" +
                    "            }\n" +
                    "        ],\n" +
                    "        \"test\": {\n" +
                    "            \"name\": \"wanghao02\",\n" +
                    "            \"prop\": {\n" +
                    "                \"addr\": \"nb\",\n" +
                    "                \"sex\": 1,\n" +
                    "                \"age\": 33,\n" +
                    "                \"bool\": false\n" +
                    "            }\n" +
                    "        }\n" +
                    "    },\n" +
                    "    \"resourceNo\": \""+data.getData().getScheduleName()+"\"\n" +
                    "}";
            connection = DefaultTcpConnection.connect("10.3.8.63", 28083);
            BizBuffer bizBuffer =connection.send(json.getBytes("UTF-8"), data.getData().getScheduleCode().getBytes("UTF-8"));
            return ResponseEntity.success(new String(bizBuffer.getSrc()));
        } catch (InterruptedException e) {
            return ResponseEntity.error();
        } catch (UnsupportedEncodingException e) {
            return ResponseEntity.error();
        }finally {
            connection.close();
        }
    }
}
