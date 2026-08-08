package com.chr.fms.process.service.impl;

import com.chr.base.BaseSerialIdServiceImpl;
import com.chr.fms.process.dto.ProcessDtsDto;
import com.chr.fms.process.entity.ProcessFlowDetailsHis;
import com.chr.fms.process.mapper.ProcessDetailsMapper;
import com.chr.fms.process.mapper.ProcessFlowDetailsHisMapper;
import com.chr.fms.process.service.ProcessFlowDetailsHisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author wanghao
 * @date 2021/6/22 10:20
 * VERSION 1.0
 */
@Service
public class ProcessFlowDetailsHisServiceImpl extends BaseSerialIdServiceImpl<ProcessFlowDetailsHisMapper, ProcessFlowDetailsHis> implements ProcessFlowDetailsHisService {
    @Autowired
    private ProcessFlowDetailsHisMapper processFlowDetailsHisMapper;
    @Autowired
    private ProcessDetailsMapper processDetailsMapper;
    @Override
    protected ProcessFlowDetailsHisMapper mapper() {
        return processFlowDetailsHisMapper;
    }
    @Override
    protected ProcessFlowDetailsHis defaultModel() {
        return new ProcessFlowDetailsHis();
    }

    @Override
    public List<ProcessDtsDto> queryProcessFlowDtsByProcessId(String processId) {
        return processFlowDetailsHisMapper.queryProcessFlowDtsByProcessId(processId);
    }
    @Override
    public Integer queryFlowDtsMaxSortByProcessId(String processId) {
        Integer i = processFlowDetailsHisMapper.queryFlowDtsMaxSortByProcessId(processId);
        if(i==null) i=0;
        return i ;
    }
}
