package com.chr.idgen;


import com.chr.cache.RedisClientService;
import com.chr.common.exception.BussinessException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Class IdGeneratorImpl
 * @author: wanghao
 * @Date:2022/1/5 9:37
 * @Version 1.0
 */
@Service("myIdGenerator")
public class IdGeneratorImpl implements IdGenerator {
    @Autowired
    private RedisClientService redisClientService;
    private MachineIdService machineIdService;
    private SnowFlakeWorker snowFlakeWorker;
    @Override
    public Long getId() throws InterruptedException {
        if(machineIdService ==null){
            machineIdService = new RedisMachineIdServiceImpl(redisClientService);
            snowFlakeWorker = SnowFlakeWorker.init(machineIdService.workId());
        }
        if(null !=snowFlakeWorker)
           return snowFlakeWorker.nextId();
        throw  new BussinessException("没有获取到Id");
    }
}
