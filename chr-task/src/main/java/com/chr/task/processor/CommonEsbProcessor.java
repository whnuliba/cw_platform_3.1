package com.chr.task.processor;

import com.alibaba.fastjson.JSON;
import com.chr.common.StringUtil;
import com.chr.common.result.Result;
import com.chr.schedule.service.TaskEsbScriptsService;
import com.chr.tcp.hander.AbstractBizHandler;
import com.chr.tcp.hander.ResponseEntity;
import com.chr.tcp.ioc.BizBean;
import com.chr.tcp.protocol.BizBuffer;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * @Class CommonEsbProcessor
 * @author: wanghao
 * @Date:2022/9/30 8:26
 * @Version 1.0
 */
//@BizBean("ESB")
@Service("ESB")
public class CommonEsbProcessor extends AbstractBizHandler {
    @Autowired
    private TaskEsbScriptsService taskEsbScriptsService;
    @Override
    protected Object bizHandler(BizBuffer bizBuffer) {
        if(bizBuffer==null)
            return new ResponseEntity(JSON.toJSONString(Result.ok(false)),StandardCharsets.UTF_8);
        byte [] msg = bizBuffer.getSrc(); //反序列化后只能是json串
        if(msg==null || msg.length==0)
            return new ResponseEntity(JSON.toJSONString(Result.ok(false)),StandardCharsets.UTF_8);
        ObjectMapper mapper = new ObjectMapper();
        try {
            Map<String,Object> map = mapper.readValue(new String(msg, Charset.forName("UTF-8")), Map.class);
            if(!map.containsKey("resourceNo") || map.get("resourceNo") ==null || !StringUtil.isNoneEmpty(map.get("resourceNo").toString())){
                return new ResponseEntity(JSON.toJSONString(Result.ok(false,"resourceNo资源号没有指定",null)),StandardCharsets.UTF_8);
            }
            if(!map.containsKey("data"))
                return new ResponseEntity(JSON.toJSONString(Result.ok(false,"没有需要处理的",null)),StandardCharsets.UTF_8);
           Object o = taskEsbScriptsService.busExec(map.get("resourceNo").toString(),map.containsKey("data")?map.get("data"):new LinkedHashMap<String,Object>());
            return new ResponseEntity(o,StandardCharsets.UTF_8);
        } catch (JsonProcessingException e) {
            return new ResponseEntity(JSON.toJSONString(Result.ok(false,"错误的json格式",null)),StandardCharsets.UTF_8);
        }catch (Exception ex){
            return new ResponseEntity(JSON.toJSONString(Result.ok(false,"错误的json格式",null)),StandardCharsets.UTF_8);
        }
    }
}
