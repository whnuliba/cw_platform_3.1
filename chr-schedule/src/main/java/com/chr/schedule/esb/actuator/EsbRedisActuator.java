package com.chr.schedule.esb.actuator;

import com.alibaba.fastjson.JSON;
import com.chr.common.StringUtil;
import com.chr.redis.CustomRedisClient;
import com.chr.schedule.esb.EsbTask;
import com.chr.schedule.esb.utils.EsbMapperUtils;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;

/**
 * @description: some desc
 * @className EsbRedisActuator
 * @author: wanghao
 * @email: wangh@chr-group.net
 * @date: 2022/10/3 8:55
 */
public class EsbRedisActuator implements EsbActuator {
    @Override
    public Object processor(EsbTask task, Map<String, Object> conf, Map<String, Object> data) {
        //发起请求
        if (conf == null || conf.size() == 0)
            return null;
        Boolean isPool = conf.containsKey("pool") ? (Boolean) conf.get("pool") : false;
        String poolKey = conf.containsKey("poolKey") ? conf.get("poolKey").toString() : "";
        String host = conf.containsKey("host") ? conf.get("host").toString() : "";
        Integer port = conf.containsKey("port") ? (Integer) conf.get("port") : 0;
        Integer index = conf.containsKey("index") ? (Integer) conf.get("index") : 0;
        if ((isPool && (!StringUtil.isNoneEmpty(host) || port > 65534 || port <= 0)))
            return null;
        CustomRedisClient client = null;
        try {
            if (isPool && StringUtil.isNoneEmpty(poolKey))
                client = CustomRedisClient.getConnect(poolKey, index);
            else
                client = CustomRedisClient.getJedisSource(host, port, index);
            //获取set
            List<Map<String, Object>> sets = conf.containsKey("set") ? (List<Map<String, Object>>) conf.get("set") : null;
            if (sets != null && sets.size() > 0) {
                for (Map<String, Object> setMap : sets) {
                    //获取key

                    EsbMapperUtils.getMapValue(setMap, data, null);
                    //保存
                    Object key = setMap.containsKey("key") ? setMap.get("key") : null;
                    Object val = setMap.containsKey("value") ? setMap.get("value") : null;
                    Object expire = setMap.containsKey("expire") ?Integer.toUnsignedLong((Integer) setMap.get("expire"))  : null;

                    if (key == null || val == null || !StringUtil.isNoneEmpty(key.toString()))
                        continue;
                    String value = "";
                    if (val instanceof String || val instanceof Number || val instanceof Boolean)
                        value = val.toString();
                    else
                        value = JSON.toJSONString(val);
                    if (expire == null) {
                        client.set(key.toString(), value);
                    } else
                        client.set(key.toString(), value, (Long) expire);
                }
            }

            //获取set
            List<Map<String, Object>> gets = conf.containsKey("get") ? (List<Map<String, Object>>) conf.get("get") : null;
            if (gets != null && gets.size() > 0) {
                for (Map<String, Object> setMap : gets) {
                    //获取key
                    EsbMapperUtils.getMapValue(setMap, data, null);
                    //保存
                    Object key = setMap.containsKey("key") ? setMap.get("key") : null;
                    if (key == null || !StringUtil.isNoneEmpty(key.toString()))
                        continue;
                    String val = client.get(key.toString());
                    ObjectMapper mapper = new ObjectMapper();
                    Map<String,Object> _map = (Map<String, Object>) data.get(GLOBAL_TASK_PREFIX+task.getId());
                    try {
                        Object ob = mapper.readValue(val, Object.class);
                        _map.put(GLOBAL_TASK_PREFIX + key.toString(), ob);
                    } catch (Exception ex) {
                        _map.put(GLOBAL_TASK_PREFIX + key.toString(), val);
                        /** 解析数组的办法
                        try {
                            JavaType javaType = mapper.getTypeFactory().constructCollectionType(List.class,Map.class);
                            List<Map> ob = mapper.readValue(val,javaType);
                            _map.put(GLOBAL_TASK_PREFIX + key.toString(), ob);
                        }catch (Exception ex2){
                            _map.put(GLOBAL_TASK_PREFIX + key.toString(), val);
                        }
                         */
                    }
                }
            }
             Map<String, Object> hashs = conf.containsKey("hash") ? (Map<String, Object>) conf.get("hash") : null;
            if (hashs != null && hashs.size() > 0){
                List<Map<String, Object>> hashPuts = hashs.containsKey("hset") ? (List<Map<String, Object>>) hashs.get("hset") : null;
                if (hashPuts != null && hashPuts.size() > 0) {
                    for (Map<String, Object> setMap : hashPuts) {
                        //获取key

                        EsbMapperUtils.getMapValue(setMap, data, null);
                        //保存
                        Object hashKey = setMap.containsKey("hashKey") ? setMap.get("hashKey") : null;
                        Object key = setMap.containsKey("key") ? setMap.get("key") : null;
                        Object val = setMap.containsKey("value") ? setMap.get("value") : null;

                        if (hashKey ==null || key == null || val == null || !StringUtil.isNoneEmpty(key.toString()))
                            continue;
                        String value = "";
                        if (val instanceof String || val instanceof Number || val instanceof Boolean)
                            value = val.toString();
                        else
                            value = JSON.toJSONString(val);
                        client.hset(hashKey.toString(),key.toString(), value);
                    }
                }

                //获取set
                List<Map<String, Object>> hgets = hashs.containsKey("hget") ? (List<Map<String, Object>>) hashs.get("hget") : null;
                if (hgets != null && hgets.size() > 0) {
                    for (Map<String, Object> setMap : hgets) {
                        //获取key
                        EsbMapperUtils.getMapValue(setMap, data, null);
                        //保存
                        Object hashkey = setMap.containsKey("hashKey") ? setMap.get("hashKey") : null;
                        Object key = setMap.containsKey("key") ? setMap.get("key") : null;
                        if (key == null || !StringUtil.isNoneEmpty(key.toString()))
                            continue;
                        String val = client.hget(hashkey.toString(),key.toString());
                        ObjectMapper mapper = new ObjectMapper();
                        Map<String,Object> _map = (Map<String, Object>) data.get(GLOBAL_TASK_PREFIX+task.getId());
                        try {
                            Object ob = mapper.readValue(val, Object.class);
                            _map.put(GLOBAL_TASK_PREFIX+hashkey.toString()+"_" + key.toString(), ob);
                        } catch (Exception ex) {
                            _map.put(GLOBAL_TASK_PREFIX+hashkey.toString()+"_" + key.toString(), val);
                            /** 解析数组的办法
                             try {
                             JavaType javaType = mapper.getTypeFactory().constructCollectionType(List.class,Map.class);
                             List<Map> ob = mapper.readValue(val,javaType);
                             _map.put(GLOBAL_TASK_PREFIX + key.toString(), ob);
                             }catch (Exception ex2){
                             _map.put(GLOBAL_TASK_PREFIX + key.toString(), val);
                             }
                             */
                        }
                    }
                }
            }

            return data;
        } catch (Exception ex) {
           return null;
        } finally {
            client.release();
        }
    }
}
