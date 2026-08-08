package com.chr.schedule.esb.pool;

import org.springframework.data.redis.connection.jedis.JedisConnectionFactory;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * @description: some desc
 * @className EsbRedisPool
 * @author: wanghao
 * @email: wangh@chr-group.net
 * @date: 2022/10/2 19:49
 */
public class EsbRedisPool {
    private Map<String,Object> redisPool = new LinkedHashMap<>();
    public void getRedisConnect(){
       // JedisConnectionFactory
    }
}
