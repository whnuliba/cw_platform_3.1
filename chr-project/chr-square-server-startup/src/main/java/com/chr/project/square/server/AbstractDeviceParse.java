package com.chr.project.square.server;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.chr.common.result.ResponseEntity;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.List;

/**
 * @author wanghao
 * @date 2021/6/28 13:24
 * VERSION 1.0
 */
public abstract class AbstractDeviceParse<T> implements Device{
    @Override
    public ResponseEntity<Object> parse(Object jsonStr) {
        Type genType = getClass().getGenericSuperclass();
        if(genType instanceof ParameterizedType){
            Type[] params = ((ParameterizedType) genType).getActualTypeArguments();
            Type type = params[0];
            Class<?> entityClass = null;
            T entity = null;
            if(type instanceof Class){
                entityClass = (Class)params[0];
                entity =  (T)JSON.parseObject(JSON.toJSONString(jsonStr),entityClass);
            }
            else if(type instanceof ParameterizedType){
                Type[] innerParams = ((ParameterizedType) type).getActualTypeArguments();
                if(innerParams.length==1 && ((ParameterizedType) type).getRawType().getTypeName().equals("java.util.List")){
                    entityClass = (Class)innerParams[0];
                    entity = (T)JSONObject.parseArray(JSON.toJSONString(jsonStr),entityClass);
                }else{
                    entityClass =(Class)((ParameterizedType) type).getRawType();
                    entity =  (T)JSON.parseObject(JSON.toJSONString(jsonStr),entityClass);
                }

            }
            return execute(entity);
        }
         return ResponseEntity.error(null);
    }
    protected abstract ResponseEntity<Object> execute(T device);
}
