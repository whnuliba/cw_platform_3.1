package com.chr.schedule.esb.actuator;

import com.chr.common.StringUtil;
import com.chr.common.exception.ESBRuntimeException;
import com.chr.common.utils.LogUtils;
import com.chr.schedule.esb.EsbTask;

import java.util.Map;

/**
 * @description: some desc
 * @className EsbActuatorFactory
 * @author: wanghao
 * @email: wangh@chr-group.net
 * @date: 2022/10/3 9:44
 */
public class EsbActuatorFactory {
    public static EsbActuator actuator(String proc){
        if("redis".equals(proc))
            return new EsbRedisActuator();
        if("soap".equals(proc))
            return new EsbSoapActuator();
        if("expr".equals(proc))
            return new EsbSpelActuator();
        if("rdb".equals(proc))
            return new EsbRdbActuator();
        if("spc".equals(proc))
            return new EsbSpcActuator();
        if("spcx".equals(proc))
            return new EsbSpcXActuator();
        if("cpk".equals(proc))
            return new EsbCpkActuator();
        if("normal".equals(proc))
            return new EsbNormalActuator(); //正太分布
        if("http".equals(proc))
            return new EsbHttpActuator();
        if("https".equals(proc))
            return new EsbHttpActuator();
        return null;
    }
    public static void handler(EsbTask task, Map<String,Object> data){
       Map<String,Object> actuator =  (Map<String, Object>) task.getActuator();
       if(actuator!=null){
           actuator.forEach((k,v)->{
               //先通过包获取到类
               EsbActuator esbActuator = null;
               if(v!=null && v instanceof Map){
                   Map<String,Object> classDriver = (Map<String, Object>) v;
                   if(classDriver.containsKey("classPlugin") && classDriver.get("classPlugin")!=null && StringUtil.isNoneEmpty(classDriver.get("classPlugin").toString())){
                       try {
                           Class clazz =  Class.forName(classDriver.get("classPlugin").toString());
                           esbActuator = (EsbActuator) clazz.newInstance();
                       } catch (ClassNotFoundException e) {
                           LogUtils.getInstance(EsbActuatorFactory.class).error("插件不存在"+e.getMessage());
                           return;
                       } catch (IllegalAccessException e) {
                           LogUtils.getInstance(EsbActuatorFactory.class).error("插件不存在"+e.getMessage());
                           return;
                       } catch (InstantiationException e) {
                           LogUtils.getInstance(EsbActuatorFactory.class).error("插件不存在"+e.getMessage());
                           return;
                       }
                   }else {
                       esbActuator = actuator(k);
                   }
               }else
                   return;
               if(esbActuator!=null) {
                   try {
                       esbActuator.processor(task, (Map<String, Object>) v,data);
                   } catch (Exception exception) {
                       throw new ESBRuntimeException(exception.getMessage());
                   }
               }
           });
       }
    }
}
