package com.chr.cache;

import org.redisson.api.RedissonClient;
import org.springframework.data.redis.core.RedisTemplate;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * @author wanghao
 * @date 2021/7/26 12:38
 * VERSION 1.0
 */
public interface RedisClientService {
     void set(String key,String value);
     void set(String key,String value,long timeout);
     void set(String key, String value, long timeout, TimeUnit timeUnit);
     Object get(String key);
     Set<String> keys(String pattern);
     boolean del(String key);
     Long del(Collection<String> keys);
     RedisTemplate<String,Object> getRedisTemplate();
     RedissonClient getRedissonClient();
     void hashPut(String key,Object hashKey,Object val);

     Object hashGet(String key,Object hashKey);

     Map<Object,Object> hashGetAll(String key);

     void hashDel(String key,Object hashKey);

}
