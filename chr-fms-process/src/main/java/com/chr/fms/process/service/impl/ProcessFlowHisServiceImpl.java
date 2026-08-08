package com.chr.fms.process.service.impl;

import com.chr.base.BaseSerialIdServiceImpl;
import com.chr.fms.process.entity.ProcessFlowHis;
import com.chr.fms.process.mapper.ProcessFlowHisMapper;
import com.chr.fms.process.service.ProcessFlowHisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author wanghao
 * @date 2021/6/22 10:20
 * VERSION 1.0
 */
@Service
public class ProcessFlowHisServiceImpl extends BaseSerialIdServiceImpl<ProcessFlowHisMapper, ProcessFlowHis> implements ProcessFlowHisService {

    @Autowired
    private ProcessFlowHisMapper processFlowHisMapper;

    @Override
    protected ProcessFlowHisMapper mapper() {
        return processFlowHisMapper;
    }

    @Override
    protected ProcessFlowHis defaultModel() {
        return new ProcessFlowHis();
    }
}
