package com.chr.project.square.fms.service.impl;

import com.chr.base.BaseServiceImpl;
import com.chr.project.square.fms.entity.ProcessDetailsTmp;
import com.chr.project.square.fms.mapper.ProcessDetailsTmpMapper;
import com.chr.project.square.fms.service.ProcessDetailsService;
import com.chr.project.square.fms.service.ProcessDetailsTmpService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author wanghao
 * @date 2021/6/22 10:20
 * VERSION 1.0
 */
@Service
public class ProcessDetailsTmpServiceImpl extends BaseServiceImpl<ProcessDetailsTmpMapper, ProcessDetailsTmp> implements ProcessDetailsTmpService {
    private final ProcessDetailsTmpMapper processDetailsTmpMapper;

    public ProcessDetailsTmpServiceImpl(ProcessDetailsTmpMapper processDetailsTmpMapper) {
        this.processDetailsTmpMapper = processDetailsTmpMapper;
    }

    @Override
    protected ProcessDetailsTmpMapper mapper() {
        return processDetailsTmpMapper;
    }
    @Override
    protected ProcessDetailsTmp defaultModel() {
        return new ProcessDetailsTmp();
    }

    @Override
    public ProcessDetailsTmp selectByFlowDtId(String flowDtId) {
        return processDetailsTmpMapper.selectByFlowDtId(flowDtId);
    }
}
