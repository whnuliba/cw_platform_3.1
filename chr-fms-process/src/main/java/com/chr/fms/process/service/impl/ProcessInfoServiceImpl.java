package com.chr.fms.process.service.impl;

import com.chr.base.BaseSerialIdServiceImpl;
import com.chr.cache.RedisClientService;
import com.chr.common.exception.BussinessException;
import com.chr.multds.dynamic.DataSource;
import com.chr.fms.process.entity.ProcessInfo;
import com.chr.fms.process.mapper.ProcessInfoMapper;
import com.chr.fms.process.service.ProcessInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author wanghao
 * @date 2021/6/22 10:20
 * VERSION 1.0
 */
@Service
public class ProcessInfoServiceImpl extends BaseSerialIdServiceImpl<ProcessInfoMapper, ProcessInfo> implements ProcessInfoService {
    @Autowired
    private ProcessInfoMapper processInfoMapper;
    @Autowired
    private RedisClientService redisClientService;
    @Override
    protected ProcessInfoMapper mapper() {
        return processInfoMapper;
    }
    @Override
    protected ProcessInfo defaultModel() {
        return new ProcessInfo();
    }

    @Override
    @DataSource("c-mes-db1")
    public List<ProcessInfo> queryAllProcess() {
        return processInfoMapper.queryAllProcess();
    }

    @Override
    public ProcessInfo selectByProcessCode(String processCode) {
        return processInfoMapper.selectByProcessCode(processCode);
    }

    @Override
    public List<ProcessInfo> selectByProcessCodes(List<String> list) {
        return processInfoMapper.selectByProcessCodes(list);
    }

    @Override
    public List<String> geGrade() {
        Map<Object, Object> objectObjectMap = redisClientService.hashGetAll("SYS_PARAMS:GRADE");

        if(objectObjectMap.size() < 1){
           throw new BussinessException("当前无档位数据,请前往系统参数增加缓存!");
        }
        List<String> returnData = new ArrayList<>();
//        objectObjectMap.forEach(item -> {
//            if(redisClientService.get(item) == null){
//                throw new BussinessException("当前无档位数据,请前往系统参数增加缓存!");
//            }
//            returnData.add((String) redisClientService.get(item));
//        });
        for(Map.Entry<Object, Object>  item : objectObjectMap.entrySet()){
            returnData.add(item.getValue() == null ? "" : item.getValue().toString());
        }
        return returnData;
    }

    @Override
    public ProcessInfo selectByProcessId(String processId) {
        return processInfoMapper.selectByProcessId(processId);
    }
}
