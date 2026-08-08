package com.chr.schedule.common;

import com.chr.base.BaseUtil;
import com.chr.cache.RedisClientService;
import com.chr.common.ApplicationContextUtils;
import com.chr.common.StringUtil;
import com.chr.common.exception.BussinessException;
import com.chr.common.utils.LogUtils;
import com.chr.schedule.entity.TaskEsbScripts;
import com.chr.schedule.esb.RegisterModel;
import com.chr.schedule.esb.xml.EsbXmlConfigurationParser;
import com.chr.schedule.service.TaskEsbScriptsService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.lang3.SerializationUtils;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * TaskNativeCcahe
 * 2023/3/2 16:26
 *
 * @author wanghao
 * @vrsion 1.0
 * IntelliJ IDEA
 * chr-platform
 */
public class TaskNativeCache {
    public final static String SERIAL_KEY_GROUP = "task:esb:serial:serial.keys";
    public final static String TASK_ESB = "task:esb";
    private static Map<String, String> nativeKey = new ConcurrentHashMap<>();
    private static Map<String, String> nativeCache = new ConcurrentHashMap<>();
    private static Map<String, String> nativeType = new ConcurrentHashMap<>();


    private static Map<String, RegisterModel> nativeModeCache = new ConcurrentHashMap<>();
    public static RegisterModel getRegisterModel(String bizCode){
        try {
            String serialKey = null;
            RedisClientService redisClientService = (RedisClientService) ApplicationContextUtils.getBean(RedisClientService.class);
            Object serialObj = redisClientService.hashGet(SERIAL_KEY_GROUP,bizCode);
            if(serialObj !=null)
            {
                serialKey = serialObj.toString();
                if(StringUtil.isNoneEmpty(serialKey) && nativeKey.containsKey(bizCode) && serialKey.equals(nativeKey.get(bizCode))){

                   if(nativeModeCache.containsKey(bizCode)){
                       RegisterModel registerModel = null;
                       registerModel = SerializationUtils.clone(nativeModeCache.get(bizCode));
                       return registerModel;
                   }
//                    if(nativeCache.containsKey(bizCode))
//                    {
//                        //RegisterModel model =nativeCache.get(bizCode);
//                        String scriptStr =nativeCache.get(bizCode);
//                        ObjectMapper objectMapper = new ObjectMapper();
//                        RegisterModel registerModel = null;
//                        registerModel = objectMapper.readValue(scriptStr, RegisterModel.class);
//                        if(registerModel!=null)
//                           return registerModel;
//                    }
                }
            }else{
                serialKey = BaseUtil.getUUID();
                redisClientService.hashPut(SERIAL_KEY_GROUP,bizCode,serialKey);
                if(nativeType.containsKey(bizCode)){
                    nativeType.remove(bizCode);
                }
            }
            //需要从二级缓存-数据库等 抓取数
            String scriptStr = "";
            Object text = redisClientService.hashGet(TASK_ESB,bizCode);
            scriptStr = text==null?"":text.toString();
            //获取到脚本
            String type = null;
            if(nativeType.containsKey(bizCode)){
                type = nativeType.get(bizCode);
            }
            if(!StringUtil.isNoneEmpty(scriptStr) || !StringUtil.isNoneEmpty(type)){
                TaskEsbScriptsService taskEsbScriptsService = (TaskEsbScriptsService) ApplicationContextUtils.getBean(TaskEsbScriptsService.class);
                TaskEsbScripts scripts = taskEsbScriptsService.selectByBussCode(bizCode);
                if(scripts==null || !StringUtil.isNoneEmpty(scripts.getScriptText()))
                   throw new Exception("没有找到注册的接口，或者接口已经被禁用"+bizCode);
                //反写一次缓存
                scriptStr = scripts.getScriptText();
                if(scripts.getStatus()!=null && scripts.getStatus()==1 ){
                    type = "xml";
                    nativeType.put(bizCode,type);
                }else{
                    type = "json";
                    nativeType.put(bizCode,type);
                }
                if(StringUtil.isNoneEmpty(scriptStr))
                    redisClientService.hashPut(TASK_ESB,bizCode,scriptStr);
            }
            RegisterModel registerModel = null;
            if("xml".equals(type)){
                registerModel =EsbXmlConfigurationParser.execute(scriptStr);
            }else {
                ObjectMapper objectMapper = new ObjectMapper();
                registerModel = objectMapper.readValue(scriptStr, RegisterModel.class);
            }
            nativeCache.put(bizCode,scriptStr);
            nativeModeCache.put(bizCode,SerializationUtils.clone(registerModel));
            nativeKey.put(bizCode,serialKey);
            return registerModel;
        }
        catch (JsonProcessingException e) {
            LogUtils.getInstance(TaskNativeCache.class).error("脚本反序列化失败"+e.getMessage());
            throw new BussinessException("脚本反序列化失败"+e.getMessage());
        }
        catch (Exception exception)
        {
            LogUtils.getInstance(TaskNativeCache.class).error("获取模板错误|"+exception.getMessage());
            throw new BussinessException("获取模板错误|"+exception.getMessage());

        }
    }
}
