package com.chr.idgen;

import com.chr.cache.RedisClientService;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.Result;
import com.chr.common.utils.LogUtils;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.RedisTemplate;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.concurrent.TimeUnit;

/**
 * @Class RedisMachineIdServiceImpl
 * @author: wanghao
 * @Date:2022/1/5 9:25
 * @Version 1.0
 */
public class RedisMachineIdServiceImpl implements MachineIdService{
    private static String WORK_ID_INCR_KEY = "lock_global_id_generator_incr";
    private static final String MAX_ID = "MAX_ID";
    private static final String IP_MACHINE_ID_MAPPING = "IP_MACHINE_ID_MAPPING";

    private RedisTemplate<String, Object> redisTemplate;

    private RedissonClient redissonClient;

    private RedisClientService redisClientService;

    private String redisKeyPrefix;

    private long WORK_ID_MAX = 1024l;

    private long workId;

    public long getWorkId() {
        return workId;
    }

    //设置RedisTemplate实例
    public void setRedisTemplate(RedisClientService redisClientService) {
        this.redisTemplate = redisClientService.getRedisTemplate();
        this.redissonClient = redisClientService.getRedissonClient();
        this.redisClientService = redisClientService;
    }

    public RedisMachineIdServiceImpl(RedisClientService redisClientService) throws InterruptedException {

        this.redisTemplate = redisClientService.getRedisTemplate();
        this.redissonClient = redisClientService.getRedissonClient();
        this.redisClientService = redisClientService;
        this.workId = initWorkId(redisClientService);
    }

    private long initWorkId(RedisClientService redisClientService) throws InterruptedException {
        RLock lock =redissonClient.getLock("lock_global_id_generator");
        try {
            if(lock.tryLock(5,60, TimeUnit.SECONDS)) {
                try{
                   long incr = redisClientService.getRedisTemplate().opsForValue().increment(WORK_ID_INCR_KEY,1);
                   if(incr>=WORK_ID_MAX){
                       redisClientService.getRedisTemplate().opsForValue().set(WORK_ID_INCR_KEY,1);
                       incr = redisClientService.getRedisTemplate().opsForValue().increment(WORK_ID_INCR_KEY,1);
                   }
                   return incr;
                }catch (Exception ex){
                    LogUtils.getInstance(this.getClass()).error("获取设备号错误{}",ex);
                    throw  ex;
                }finally {
                    lock.unlock();
                }
            }
        } catch (InterruptedException e) {
            LogUtils.getInstance(this.getClass()).error("获取设备号错误{}",e);
            throw e;
        }
        return 0;
    }

    // 设置redisKey前缀，如果多个业务使用同一个Redis集群，使用不同的Redis前缀进行区分
    public void setRedisKeyPrefix(String redisKeyPrefix) {
        this.redisKeyPrefix = redisKeyPrefix;
    }

    @Override
    public Long getMachineId() throws BussinessException {
        String host;
        try {
            //获取本机IP地址
            host = InetAddress.getLocalHost().getHostAddress();
        } catch (UnknownHostException e) {
            throw new BussinessException("Can not get the host!", e);
        }
        if (redisTemplate == null) {
            throw new BussinessException("Can not get the redisTemplate instance!");
        }
        if (redisKeyPrefix == null) {
            throw new BussinessException("The redis key prefix is null,please set redis key prefix first!");
        }
        HashOperations<String, Object, Long> hashOperations = redisTemplate.opsForHash();
        //通过IP地址在Redis中的映射，找到本机的MachineId
        Long result = hashOperations.get(redisKeyPrefix + IP_MACHINE_ID_MAPPING, host);
        if (result != null) {
            return result;
        }
        //如果没有找到，说明需要对该实例进行新增MachineId，使用Redis的自增函数，生成一个新的MachineId
        Long incrementResult = redisTemplate.opsForValue().increment(redisKeyPrefix + MAX_ID, 1L);
        if (incrementResult == null) {
            throw new BussinessException("Get the machine id failed,please check the redis environment!");
        }
        //将生成的MachineId放入Redis中，方便下次查找映射
        hashOperations.put(redisKeyPrefix + IP_MACHINE_ID_MAPPING, host, incrementResult);
        return incrementResult;
    }

    @Override
    public long workId() {
        return this.workId;
    }
}
