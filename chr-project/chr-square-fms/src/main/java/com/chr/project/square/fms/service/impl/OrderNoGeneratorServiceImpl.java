package com.chr.project.square.fms.service.impl;

import com.chr.base.BaseServiceImpl;
import com.chr.base.BaseUtil;
import com.chr.common.StringUtil;
import com.chr.common.result.Result;
import com.chr.project.square.fms.entity.OrderNoGenerator;
import com.chr.project.square.fms.mapper.OrderNoGeneratorMapper;
import com.chr.project.square.fms.service.OrderNoGeneratorService;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.TimeUnit;

/**
 * @author wanghao
 * @date 2021/8/15 15:39
 * VERSION 1.0
 */
@Service
public class OrderNoGeneratorServiceImpl extends BaseServiceImpl<OrderNoGeneratorMapper, OrderNoGenerator> implements OrderNoGeneratorService {
    @Autowired
    private OrderNoGeneratorMapper generatorMapper;
    @Autowired
    private RedissonClient redissonClient;
    @Override
    protected OrderNoGeneratorMapper mapper() {
        return generatorMapper;
    }

    @Override
    protected OrderNoGenerator defaultModel() {
        return new OrderNoGenerator();
    }

    @Override
    public Result<String> generatorNo(String clz) {
        RLock lock =redissonClient.getLock("lock_fms_generatorNo");
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMM");
        String prefix =dateFormat.format(new Date());
        try {
            if(lock.tryLock(5,60, TimeUnit.SECONDS)) {
                try{
                    OrderNoGenerator generator = generatorMapper.selectByClzAndPrefix(clz,prefix);
                    if(generator ==null){
                        generator = new OrderNoGenerator();
                        generator.saveInit();
                        generator.setId(BaseUtil.getUUID());
                        generator.setIncrease(1);
                        generator.setPrefix(prefix);
                        generator.setClassification(clz);
                        int i =generatorMapper.insert(generator);
                        if(i<=0)
                            return Result.ok(false);
                        return Result.ok(true,null, prefix+String.format("%04d", 1));
                    }
                    return Result.ok(true,null,prefix+String.format("%04d", generator.getIncrease()));
                }catch (Exception ex){
                    return Result.ok(false,ex.getMessage());
                }finally {
                    lock.unlock();
                }
            }
        } catch (InterruptedException e) {
            return Result.ok(false,e.getMessage());
        }
        return Result.ok(false);
    }

    @Override
    @Transactional(rollbackFor = Exception.class,isolation = Isolation.READ_COMMITTED,propagation = Propagation.REQUIRED)
    public Result<String> generatorNo(String clz,String pfix,String lockStr) {
        String lkStr = "lock_fms_common_generatorNo";
        if(StringUtil.isNoneEmpty(lockStr))
            lkStr=lockStr;
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMM");
        String prefix =dateFormat.format(new Date());
        if(StringUtil.isNoneEmpty(pfix))
            prefix= pfix;
        RLock lock =redissonClient.getLock(lkStr);
        try {
            if(lock.tryLock(5,60, TimeUnit.SECONDS)) {
                try{
                    OrderNoGenerator generator = generatorMapper.selectByClzAndPrefix(clz,prefix);
                    if(generator ==null){
                        generator = new OrderNoGenerator();
                        generator.saveInit();
                        generator.setId(BaseUtil.getUUID());
                        generator.setIncrease(1);
                        generator.setPrefix(prefix);
                        generator.setClassification(clz);
                        int i =generatorMapper.insert(generator);
                        if(i<=0)
                            return Result.ok(false);
                        return Result.ok(true,null, prefix+String.format("%04d", 1));
                    }
                    return Result.ok(true,null,prefix+String.format("%04d", generator.getIncrease()));
                }catch (Exception ex){
                    return Result.ok(false,ex.getMessage());
                }finally {
                    lock.unlock();
                }
            }
        } catch (InterruptedException e) {
            return Result.ok(false,e.getMessage());
        }
        return Result.ok(false);
    }

    @Override
    @Transactional(rollbackFor = Exception.class,isolation = Isolation.READ_COMMITTED,propagation = Propagation.REQUIRED)
    public Result<String> generatorNo(String clz,String pfix,int seqLen,String lockStr) {
        if(seqLen==0)
            seqLen=6;
        String lkStr = "lock_fms_common_generatorNo";
        if(StringUtil.isNoneEmpty(lockStr))
            lkStr=lockStr;
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMM");
        String prefix =dateFormat.format(new Date());
        if(StringUtil.isNoneEmpty(pfix))
            prefix= pfix;
        RLock lock =redissonClient.getLock(lkStr);
        try {
            if(lock.tryLock(5,60, TimeUnit.SECONDS)) {
                try{
                    OrderNoGenerator generator = generatorMapper.selectByClzAndPrefix(clz,prefix);
                    if(generator ==null){
                        generator = new OrderNoGenerator();
                        generator.saveInit();
                        generator.setId(BaseUtil.getUUID());
                        generator.setIncrease(1);
                        generator.setPrefix(prefix);
                        generator.setClassification(clz);
                        int i =generatorMapper.insert(generator);
                        if(i<=0)
                            return Result.ok(false);
                        return Result.ok(true,null, prefix+String.format("%0"+seqLen+"d", 1));
                    }
                    return Result.ok(true,null,prefix+String.format("%0"+seqLen+"d", generator.getIncrease()));
                }catch (Exception ex){
                    return Result.ok(false,ex.getMessage());
                }finally {
                    lock.unlock();
                }
            }
        } catch (InterruptedException e) {
            return Result.ok(false,e.getMessage());
        }
        return Result.ok(false);
    }
}
