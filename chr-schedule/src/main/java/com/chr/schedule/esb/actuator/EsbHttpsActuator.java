package com.chr.schedule.esb.actuator;

import com.alibaba.fastjson.JSON;
import com.chr.common.ParamsUtils;
import com.chr.common.StringUtil;
import com.chr.common.exception.ESBException;
import com.chr.common.exception.ESBRuntimeException;
import com.chr.common.result.Result;
import com.chr.common.utils.LogUtils;
import com.chr.communication.http.HttpUtil;
import com.chr.schedule.esb.EsbHttp;
import com.chr.schedule.esb.EsbTask;
import com.chr.schedule.esb.utils.EsbMapperUtils;
import com.chr.schedule.service.TaskEsbScriptsService;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * EsbHttpsActuator
 * 2022/11/16 18:35
 *
 * @author wanghao
 * @vrsion 1.0
 * IntelliJ IDEA
 * chr-platform
 */
public class EsbHttpsActuator implements EsbActuator {
    @Override
    public Object processor(EsbTask task, Map<String, Object> conf, Map<String, Object> map) throws Exception {
        //发起请求
        EsbHttp http = null;
        if(conf!=null){
            String json = JSON.toJSONString(conf);
            ObjectMapper mapper = new ObjectMapper();
            http=  mapper.readValue(json,EsbHttp.class);
        }
        if(http==null)
            return Result.ok(true);
        Object args = http.getArgs();
        if(args ==null)
            args = new LinkedHashMap<>();
        //获取参数
        String argsStr = JSON.toJSONString(args);
        try {
            if(!http.isArray() && args instanceof Map)
            {
                Map<String,Object> _map = new LinkedHashMap<>();
                Map<String,Object> rDataHed =(Map<String,Object>)args;
                rDataHed.forEach((k,v)->{
                    if(map!=null && !ParamsUtils.isRefArg(v==null?"":v.toString(),null) && map.containsKey(k)) {
                        _map.put(k,map.get(k));
                    }else {
                        _map.put(k,v);
                    }
                });
                argsStr = JSON.toJSONString(_map);
                argsStr =ParamsUtils.parseArgsProperties(argsStr,map,(m,s)->{
                    return EsbMapperUtils.getValue(m,s,"\"",true);
                });
            }
            else if(http.isArray()){
                String arrKey = http.getArrayKey();
                if(!StringUtil.isNoneEmpty(http.getArrayKey()))
                    throw new ESBException("http的入参类型是数组，但没有配置需要引用的key");
                String keyStr = ParamsUtils.getArgStr(arrKey.toString(),null);
                Object _args = EsbMapperUtils.getValue(map,keyStr,"",false);
                argsStr = JSON.toJSONString(_args);
            }
            String method = http.getMethod()==null?"POST":http.getMethod().toUpperCase();
            String resultStr = "";

            //处理请求上来的http
            if(map.containsKey(TaskEsbScriptsService.GLOBAL_PARAMS_REQUEST_HEADER)){
                Object hedObj = map.get(TaskEsbScriptsService.GLOBAL_PARAMS_REQUEST_HEADER);
                final EsbHttp _http = http;
                if(hedObj!=null && hedObj instanceof Map){
                    if(_http.getHeaders()==null) _http.setHeaders(new LinkedHashMap<>());
                    Map<String,String> hedMap  = (Map<String, String>) hedObj;
                    hedMap.forEach((k,v)->{
                        _http.getHeaders().merge(k,v,(k1,k2)->k1);
                    });
                }
            }

            boolean async = http.isAsync();
            if(!async){
                if("POST".equals(method))
                    resultStr = HttpUtil.doPostToHttps(http.getRemoteUrl(),argsStr,http.getHeaders(),http.getTimeout());
                else if("GET".equals(method))
                    resultStr = HttpUtil.doGetToHttps(http.getRemoteUrl(),argsStr,http.getHeaders(),http.getTimeout());
                else
                    return Result.ok(false);
            }else{
                if("POST".equals(method))
                    HttpUtil.doPostAsyncToHttps(http.getRemoteUrl(), argsStr, http.getHeaders(), http.getTimeout(), null);
                else if("GET".equals(method))
                    HttpUtil.doGetAsyncToHttps(http.getRemoteUrl(),argsStr,http.getHeaders(),http.getTimeout(),null);
                else
                    return Result.ok(false);
            }

            //写入到上下文
            Map<String,Object> _map = (Map<String, Object>) map.get(GLOBAL_TASK_PREFIX+task.getId());
            if(_map==null){
                _map = new LinkedHashMap<>();
                map.put(GLOBAL_TASK_PREFIX+task.getId(),_map);
            }
            if(_map!=null)
            {
                //响应部分
                try {
                    ObjectMapper mapper = new ObjectMapper();
                    if(StringUtil.isNoneEmpty(resultStr)){
                        if(!StringUtil.isNoneEmpty(http.getId()))
                            http.setId(task.getId());
                        try {
                            _map.put(GLOBAL_TASK_PREFIX+http.getId(),mapper.readValue(resultStr,Object.class));
                        }catch (Exception ex){
                            _map.put(GLOBAL_TASK_PREFIX+http.getId(),resultStr);
                        }
                    }
                }catch (Exception ex){
                    throw new ESBException("反序列化错误"+ex.getMessage());
                }
            }

            return Result.ok(true,null,resultStr);

        }catch (ESBRuntimeException e){
            LogUtils.getInstance(this.getClass()).error(e.getMessage());
            throw e;
        }
        catch (Exception exception) {
            LogUtils.getInstance(this.getClass()).error(exception.getMessage());
            throw new ESBRuntimeException(exception.getMessage());
        }
    }
}
