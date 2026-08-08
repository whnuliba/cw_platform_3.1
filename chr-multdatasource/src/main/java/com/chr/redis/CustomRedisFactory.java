package com.chr.redis;

import com.chr.common.StringUtil;
import com.chr.common.utils.LogUtils;
import com.chr.config.CustomRedisConfig;
import org.springframework.boot.context.properties.bind.Bindable;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.context.properties.source.ConfigurationPropertyName;
import org.springframework.boot.context.properties.source.ConfigurationPropertySource;
import org.springframework.boot.context.properties.source.MapConfigurationPropertySource;
import org.yaml.snakeyaml.Yaml;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.JedisPoolConfig;

import javax.sql.DataSource;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * @description: some desc
 * @className CustomRedisFactory
 * @author: wanghao
 * @email: wangh@chr-group.net
 * @date: 2022/10/2 20:26
 */
public class CustomRedisFactory {
    private final static Map<String, JedisPool> redisPool = new LinkedHashMap<>();
    public static void loadYaml(String src) {
        final List<String> currRegDs = new ArrayList<>();
        if(src==null || "".equals(src.trim())){
            redisPool.forEach((k,v)->{
                currRegDs.add(k);
            });
            if(currRegDs.size()==0)
                return;
            currRegDs.forEach(c->{
                removeRedisDataSource(c);
            });
            return;
        }
        Yaml yaml = new Yaml();
        List<Map> configs = yaml.load(src);
        //解析获取到key
        final List<String> keys = new ArrayList<>();
        configs.forEach(item->{
            if(item.containsKey("key") && item.get("key")!=null)
                keys.add(item.get("key").toString());
        });
        redisPool.forEach((k,v)->{
            currRegDs.add(k);
        });
        currRegDs.forEach(c->{
            if(!keys.contains(c))
            {
                removeRedisDataSource(c);
            }
        });
        addRedisDataSource(configs);
    }

    private static void addRedisDataSource(List<Map> configs){
        for (Map map :configs){

            if(!map.containsKey("key") || map.get("key")==null ||!StringUtil.isNoneEmpty(map.get("key").toString()))
                return;
            if(redisPool.containsKey(map.get("key")))
                continue;
            if(!map.containsKey("host") || map.get("host")==null ||!StringUtil.isNoneEmpty(map.get("host").toString())){
                LogUtils.getInstance(CustomRedisFactory.class).info(map.get("key").toString()+"对应的host为空");
                return;
            }
            if(!map.containsKey("port") || map.get("port")==null){
                LogUtils.getInstance(CustomRedisFactory.class).info(map.get("key").toString()+"对应的port为空");
                return;
            }

            CustomRedisConfig config =  new CustomRedisConfig();
            config.setHost(map.get("host").toString());
            config.setPort((Integer) map.get("port"));
            if(map.containsKey("pool") && map.get("pool")!=null && ((Map)map.get("pool")).size()>0){
                JedisPoolConfig jedisPoolConfig = bind(JedisPoolConfig.class, (Map) map.get("pool"));
                config.setPool(jedisPoolConfig);
            }

            JedisPool pool = new JedisPool(config.getPool(),config.getHost(),config.getPort());
            redisPool.put(map.get("key").toString(),pool);
        }
    }
    private static void removeRedisDataSource(String key){
        if(redisPool.containsKey(key)){
            JedisPool pool = redisPool.remove(key);
            pool.close();
        }

    }
    public  static <T> T bind(Class<T> clazz, Map properties) {
        ConfigurationPropertySource source = new MapConfigurationPropertySource(properties);
        Binder binder = new Binder(new ConfigurationPropertySource[]{source});
        // 通过类型绑定参数并获得实例对象
        return binder.bind(ConfigurationPropertyName.EMPTY, Bindable.of(clazz)).get();
    }
    public static Jedis getJedis(String key){
        if(!redisPool.containsKey(key))
            return null;
        JedisPool pool = redisPool.get(key);
        return pool.getResource();
    }
}
