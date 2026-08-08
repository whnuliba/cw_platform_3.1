package com.chr.fms.process.service.impl;

import com.chr.base.BaseSerialIdServiceImpl;
import com.chr.fms.process.entity.ProcessDetails;
import com.chr.fms.process.mapper.ProcessDetailsMapper;
import com.chr.fms.process.service.ProcessDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author wanghao
 * @date 2021/6/22 10:20
 * VERSION 1.0
 */
@Service
public class ProcessDetailsServiceImpl extends BaseSerialIdServiceImpl<ProcessDetailsMapper, ProcessDetails> implements ProcessDetailsService {
    @Autowired
    private ProcessDetailsMapper processDetailsMapper;
    @Override
    protected ProcessDetailsMapper mapper() {
        return processDetailsMapper;
    }
    @Override
    protected ProcessDetails defaultModel() {
        return new ProcessDetails();
    }

    @Override
    public ProcessDetails selectByFlowDtId(String flowDtId) {
        return processDetailsMapper.selectByFlowDtId(flowDtId);
    }
    @Override
    public ProcessDetails selectByProcessId(String processId,String flowDtId) {
        return processDetailsMapper.selectByProcessId(processId,flowDtId);
    }
}
