package com.chr.project.square.fms.service.impl;

import com.chr.base.BaseServiceImpl;
import com.chr.common.ErrorCode;
import com.chr.common.exception.BussinessException;
import com.chr.project.square.fms.dto.ChangeProcessFlowSortDto;
import com.chr.project.square.fms.dto.ProcessDtsDto;
import com.chr.project.square.fms.entity.ProcessFlowDetails;
import com.chr.project.square.fms.entity.ProcessFlowDetailsHis;
import com.chr.project.square.fms.mapper.ProcessDetailsMapper;
import com.chr.project.square.fms.mapper.ProcessFlowDetailsHisMapper;
import com.chr.project.square.fms.mapper.ProcessFlowDetailsMapper;
import com.chr.project.square.fms.service.ProcessFlowDetailsHisService;
import com.chr.project.square.fms.service.ProcessFlowDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author wanghao
 * @date 2021/6/22 10:20
 * VERSION 1.0
 */
@Service
public class ProcessFlowDetailsHisServiceImpl extends BaseServiceImpl<ProcessFlowDetailsHisMapper, ProcessFlowDetailsHis> implements ProcessFlowDetailsHisService {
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
