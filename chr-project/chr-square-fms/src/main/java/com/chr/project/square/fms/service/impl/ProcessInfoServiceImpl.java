package com.chr.project.square.fms.service.impl;

import com.chr.base.BaseServiceImpl;
import com.chr.project.square.fms.entity.ProcessInfo;
import com.chr.project.square.fms.mapper.ProcessInfoMapper;
import com.chr.project.square.fms.service.ProcessInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author wanghao
 * @date 2021/6/22 10:20
 * VERSION 1.0
 */
@Service
public class ProcessInfoServiceImpl extends BaseServiceImpl<ProcessInfoMapper, ProcessInfo> implements ProcessInfoService {
    @Autowired
    private ProcessInfoMapper processInfoMapper;
    @Override
    protected ProcessInfoMapper mapper() {
        return processInfoMapper;
    }
    @Override
    protected ProcessInfo defaultModel() {
        return new ProcessInfo();
    }

    @Override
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
}
