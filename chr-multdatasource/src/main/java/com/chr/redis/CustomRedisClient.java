package com.chr.redis;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.params.SetParams;
import java.util.Map;
import java.util.Set;

/**
 * @description: some desc
 * @className CustomRedisClient
 * @author: wanghao
 * @email: wangh@chr-group.net
 * @date: 2022/10/2 20:24
 */
public class CustomRedisClient {
     private Jedis jedis;
     private int index;

     public CustomRedisClient(Jedis jedis) {
          this.jedis = jedis;
     }
     public CustomRedisClient(Jedis jedis,int index) {
          this.jedis = jedis;
          this.index = index;
          this.select(index);
     }

     public static CustomRedisClient getJedisSource(String host,int port){
          Jedis jedis = new Jedis(host,port);
          return new CustomRedisClient(jedis);
     }

     public static CustomRedisClient getJedisSource(String host,int port,int index){
          Jedis jedis = new Jedis(host,port);
          return new CustomRedisClient(jedis,index);
     }
     public static CustomRedisClient getConnect(String key){
         return new CustomRedisClient(CustomRedisFactory.getJedis(key));
     }
     public static CustomRedisClient getConnect(String key,int index){
          return new CustomRedisClient(CustomRedisFactory.getJedis(key),index);
     }

     public String set(String key,String val){
        return jedis.set(key,val);
     }
     public String set(String key,String val,long expire){
          SetParams params =new SetParams();
          params.ex(expire);
          return jedis.set(key,val,params);
     }
     public void del(String key){
          jedis.del(key);
     }
     public void expire(String key,long expire){
          jedis.expire(key,expire);
     }
     public long is(String ... key){
         return jedis.exists(key);
     }
     public Set<String> keys(String pattern){
          return jedis.keys(pattern);
     }
     public String get(String key){
          return jedis.get(key);
     }
     public void hset(String k1,String k2,String val){
          jedis.hset(k1,k2,val);
     }
     public void hset(String k1, Map<String,String> val){
          jedis.hset(k1,val);
     }
     public String hget(String k1,String k2){
          return jedis.hget(k1,k2);
     }
     public void hdel(String k1,String ... k2){
           jedis.hdel(k1,k2);
     }
     public  void select(int index){
          jedis.select(index);
     }
     public void release(){
          if(jedis!=null)
              jedis.close();
     }
}
