package com.chr.sso;

import com.alibaba.fastjson.JSON;
import com.chr.cache.RedisClientService;
import com.chr.common.CurrentUserHolder;
import com.chr.common.CurrentUserInfoHolder;
import com.chr.common.Request;
import com.chr.common.exception.GlobalExceptionDictionary;
import com.chr.common.result.ResponseEntity;
import com.chr.communication.http.HttpUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * OperationI18nService
 * 2022/11/1 14:46
 *
 * @author wanghao
 * @vrsion 1.0
 * IntelliJ IDEA
 * chr-platform
 */
@Service
public class OperationI18nService {
    @Value("${sso.url}")
    private String authUrlPath;
    @Value("${sso.i18n.enable:true}")
    private boolean enable;
    @Autowired
    private HttpUtil httpUtil;

    @Autowired
    private RedisClientService redisClientService;
    public String i18n(String code,String ln,String defaultStr){
        if(!enable)
            return defaultStr;
        //先在本地找
       Map<String,Object> map =  GlobalExceptionDictionary.getExceptionDictionary(code);
       if(map!=null && map.containsKey(ln))
       {
           Object o = map.get(ln);
           if(o!=null)
               return o.toString();
       }
        String _url;
        if(authUrlPath.endsWith("/")){
            _url =authUrlPath+"i18n/guest/get-i18n";
        }else
            _url=authUrlPath+"/i18n/guest/get-i18n";
        ResponseEntity re =  httpUtil.postJson(_url,null,Request.create(code));
        if(re.getCode()==200){
            Object data = re.getData();
            if(data==null)
                return defaultStr==null?"not found i18n string":defaultStr;
            if(data!=null){
                ObjectMapper objectMapper = new ObjectMapper();
                try {
                    String str = JSON.toJSONString(data);
                    Object mapData = objectMapper.readValue(str,Object.class);
                    GlobalExceptionDictionary.setExceptionDictionary(code, (Map<String, Object>) mapData);
                    if(((Map<String, Object>) mapData).containsKey(ln)){
                        Object o = ((Map<String, Object>) mapData).get(ln);
                        if(o!=null)
                            return o.toString();
                    }
                }catch (Exception e){
                    return defaultStr==null?"not found i18n string":defaultStr;
                }
            }else{
                return defaultStr==null?"not found i18n string":defaultStr;
            }
        }
        return defaultStr==null?"not found i18n string":defaultStr;
    }

    /**
     *
     * @param enable118n 是否允许I18N
     * @param code 编码
     * @param ln 语言
     * @param defaultStr 默认字符串
     * @return
     */
    public String i18n(boolean enable118n,String code,String ln,String defaultStr){
        if(!enable)
            return defaultStr;
        if(!enable118n)
            return defaultStr;
        //先在本地找
        String result = null;
        Map<String,Object> map =  GlobalExceptionDictionary.getExceptionDictionary(code);
        if(map!=null && map.containsKey(ln))
        {
            Object o = map.get(ln);
            if(o!=null)
                return o.toString();
        }
        Object o = redisClientService.hashGet("page.param.I18N","CommonI18N");
        if(o!=null){
            String json =  o.toString();
            ObjectMapper objectMapper = new ObjectMapper();
            try {
                Object mapData =   objectMapper.readValue(json,Object.class);
                if(mapData instanceof Map){
                    Map<String,Object> exeMap =(Map<String, Object>) mapData;
                    if(exeMap.containsKey("exception") && exeMap.get("exception")!=null && exeMap.get("exception") instanceof Map){
                       Map<String,Map<String,Object>> exeList = (Map<String, Map<String, Object>>) exeMap.get("exception");
                       GlobalExceptionDictionary.setExceptionDictionaryAll(exeList);
                       if(exeList.containsKey(code) && exeList.get(code) !=null && exeList.get(code) instanceof Map){
                           Map<String,Object> i18n = exeList.get(code);
                           if(i18n.containsKey(ln) && i18n.get(ln) !=null){
                               result = i18n.get(ln).toString();
                           }
                       }
                    }
                }
                //若没有在二级缓存招到，直接想标准18N中心获取
                if(result==null){
                    String _url;
                    if(authUrlPath.endsWith("/")){
                        _url =authUrlPath+"i18n/guest/get-i18n";
                    }else
                        _url=authUrlPath+"/i18n/guest/get-i18n";
                    ResponseEntity re =  httpUtil.postJson(_url,null,Request.create(code));
                    if(re.getCode()==200){
                        Object data = re.getData();
                        if(data==null)
                            return defaultStr==null?"not found i18n string":defaultStr;
                        if(data!=null){
                            String str = JSON.toJSONString(data);
                            Object mapData1 = objectMapper.readValue(str,Object.class);
                            GlobalExceptionDictionary.setExceptionDictionary(code, (Map<String, Object>) mapData1);
                            if(((Map<String, Object>) mapData1).containsKey(ln)){
                                Object o1 = ((Map<String, Object>) mapData1).get(ln);
                                if(o1!=null)
                                    result = o1.toString();
                            }
                        }
                    }
                }
                if(result!=null)
                    return result;
            } catch (Exception e) {
                return defaultStr==null?"not found i18n string":defaultStr;
            }
        }
        return defaultStr;
    }
}
