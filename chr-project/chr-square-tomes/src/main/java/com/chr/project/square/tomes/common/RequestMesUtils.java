package com.chr.project.square.tomes.common;

import com.alibaba.fastjson.JSON;
import com.chr.common.result.Result;
import com.chr.communication.http.HttpUtil;
import com.chr.project.square.tomes.result.EveMesResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * ClassName RequstMesUtils
 * Description
 * Create by 王浩
 * Date 2021/9/25 20:09
 */
@Component
public class RequestMesUtils {
  @Autowired
  private HttpUtil httpUtil;
  public EveMesResponse request(String url, Map<String,String> headers, String data){
     String json = httpUtil.post(url, headers,data);
     EveMesResponse  eveMesResponse = JSON.parseObject(json,EveMesResponse.class);
     return  eveMesResponse;
  }
  public Result request(String url,  Object data){
    Map<String,String> headers  = new HashMap<>();
    String json = httpUtil.post(url, headers,data);
    EveMesResponse  eveMesResponse = JSON.parseObject(json,EveMesResponse.class);
    if(eveMesResponse.isSuccess())
      return Result.ok(true,null,eveMesResponse.getData());
    return   Result.ok(false,eveMesResponse.getMessage());
  }

    public Result requestStr(String url,  Object data){
        Map<String,String> headers  = new HashMap<>();
         String json = httpUtil.postStr(url, headers,data);
         EveMesResponse  eveMesResponse = JSON.parseObject(json,EveMesResponse.class);
        if(eveMesResponse.isSuccess())
            return Result.ok(true,null,eveMesResponse.getData());
        return   Result.ok(false,eveMesResponse.getMessage());
    }
}

