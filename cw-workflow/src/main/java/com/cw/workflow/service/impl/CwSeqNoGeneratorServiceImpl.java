package com.cw.workflow.service.impl;

import com.chr.base.BaseServiceImpl;
import com.chr.base.BaseUtil;
import com.chr.common.StringUtil;
import com.chr.common.result.Result;
import com.cw.workflow.mapper.CwSeqNoGeneratorMapper;
import com.cw.workflow.model.CwSeqNoGenerator;
import com.cw.workflow.service.CwSeqNoGeneratorService;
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
 * @Class MdmSeqNoGeneratorServiceImpl
 * @author: wanghao
 * @Date:2022/6/21 15:31
 * @Version 1.0
 */
@Service
public class CwSeqNoGeneratorServiceImpl extends BaseServiceImpl<CwSeqNoGeneratorMapper, CwSeqNoGenerator> implements CwSeqNoGeneratorService {
    @Autowired
    private CwSeqNoGeneratorMapper generatorMapper;
    @Autowired
    private RedissonClient redissonClient;
    @Override
    protected CwSeqNoGeneratorMapper mapper() {
        return generatorMapper;
    }

    @Override
    protected CwSeqNoGenerator defaultModel() {
        return new CwSeqNoGenerator();
    }

    @Override
    @Transactional(rollbackFor = Exception.class,isolation = Isolation.READ_COMMITTED,propagation = Propagation.REQUIRED)
    public Result<String> generatorNo(String clz) {
        RLock lock =redissonClient.getLock("lock_mdm_generatorNo");
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMM");
        String prefix =dateFormat.format(new Date());
        try {
            if(lock.tryLock(5,60, TimeUnit.SECONDS)) {
                try{
                    generatorMapper.updateByClzAndPrefix(clz,prefix);

                    CwSeqNoGenerator generator = generatorMapper.selectByClzAndPrefix(clz,prefix);
                    if(generator ==null){
                        generator = new CwSeqNoGenerator();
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

    public Result<String> generatorNo(String clz, String pfix, String lockStr) {
        String lkStr = "lock_mdm_common_generatorNo";
        if(StringUtil.isNoneEmpty(lockStr))
            lkStr=lockStr;
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMM");
        String prefix =dateFormat.format(new Date());
        if(StringUtil.isNoneEmpty(pfix))
            prefix= pfix+prefix;
        RLock lock =redissonClient.getLock(lkStr);
        try {
            if(lock.tryLock(5,60, TimeUnit.SECONDS)) {
                try{
                    generatorMapper.updateByClzAndPrefix(clz,prefix);

                    CwSeqNoGenerator generator = generatorMapper.selectByClzAndPrefix(clz,prefix);
                    if(generator ==null){
                        generator = new CwSeqNoGenerator();
                        generator.saveInit();
                        generator.setId(BaseUtil.getUUID());
                        generator.setIncrease(1);
                        generator.setPrefix(prefix);
                        generator.setClassification(clz);
                        int i =generatorMapper.insert(generator);
                        if(i<=0)
                            return Result.ok(false);
                        return Result.ok(true,null, prefix+String.format("%05d", 1));
                    }
                    return Result.ok(true,null,prefix+String.format("%05d", generator.getIncrease()));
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
    public Result<String> generatorNo(String clz, String pfix, int seqLen, String lockStr) {
        if(seqLen==0)
            seqLen=6;
        String lkStr = "lock_mdm_common_generatorNo";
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
                    generatorMapper.updateByClzAndPrefix(clz,prefix);

                    CwSeqNoGenerator generator = generatorMapper.selectByClzAndPrefix(clz,prefix);
                    if(generator ==null){
                        generator = new CwSeqNoGenerator();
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
