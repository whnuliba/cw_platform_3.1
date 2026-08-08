package com.chr.cache;

import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collector;
import java.util.stream.Collectors;

/**
 * @author wanghao
 * @date 2021/7/26 12:32
 * VERSION 1.0
 * 动态切换DB
 * JedisConnectionFactory factory =
 * (JedisConnectionFactory) redisTemplate.getConnectionFactory();
 * factory.setDatabase(dbIndex);//dbindex是想切换的db
 * redisTemplate.setConnectionFactory(factory);
 */
@Component
public class RedisClientServiceImpl implements RedisClientService{
    @Autowired
    private RedissonClient redissonClient;
    @Autowired
    private RedisTemplate<String,Object> redisTemplate;
    @Override
    public void set(String key,String value){
        redisTemplate.opsForValue().set(key,value);
    }
    @Override
    public void set(String key, String value, long timeout){
        redisTemplate.opsForValue().set(key,value,timeout, TimeUnit.SECONDS);
    }

    @Override
    public void set(String key, String value, long timeout, TimeUnit timeUnit) {
        redisTemplate.opsForValue().set(key,value,timeout, timeUnit);
    }
    @Override
    public Object get(String key){
        return redisTemplate.opsForValue().get(key);
    }

    @Override
    public Set<String> keys(String pattern) {
        return redisTemplate.keys(pattern);
    }

    @Override
    public boolean del(String key) {
       return redisTemplate.delete(key);
    }
    @Override
    public Long del(Collection<String> keys) {
        return redisTemplate.delete(keys);
    }

    @Override
    public RedisTemplate<String, Object> getRedisTemplate() {
        return redisTemplate;
    }

    @Override
    public RedissonClient getRedissonClient() {
        return redissonClient;
    }

    public void hashPut(String key,Object hashKey,Object val){
        redisTemplate.opsForHash().put(key,hashKey,val);
    }

    public Object hashGet(String key,Object hashKey){
       return redisTemplate.opsForHash().get(key,hashKey);
    }

    @Override
    public Map<Object, Object> hashGetAll(String key) {
        Map<Object, Object> mapHash =  redisTemplate.opsForHash().entries(key);
        return mapHash;
    }
    @Override
    public void hashDel(String key, Object hashKey) {
        redisTemplate.opsForHash().delete(key,hashKey);
    }
}
