package com.chr.project.square.fms.service.impl;

import com.chr.base.BaseServiceImpl;
import com.chr.common.ErrorCode;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.ResponseEntity;
import com.chr.project.square.fms.dto.ChangeProcessFlowSortDto;
import com.chr.project.square.fms.dto.ProcessDtsDto;
import com.chr.project.square.fms.entity.ProcessFlowDetails;
import com.chr.project.square.fms.mapper.ProcessDetailsMapper;
import com.chr.project.square.fms.mapper.ProcessFlowDetailsMapper;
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
public class ProcessFlowDetailsServiceImpl extends BaseServiceImpl<ProcessFlowDetailsMapper, ProcessFlowDetails> implements ProcessFlowDetailsService {
    @Autowired
    private ProcessFlowDetailsMapper processFlowDetailsMapper;
    @Autowired
    private ProcessDetailsMapper processDetailsMapper;
    @Override
    protected ProcessFlowDetailsMapper mapper() {
        return processFlowDetailsMapper;
    }
    @Override
    protected ProcessFlowDetails defaultModel() {
        return new ProcessFlowDetails();
    }
    @Override
    public List<ProcessDtsDto> queryProcessFlowDtsByProcessId(String processId) {
        return processFlowDetailsMapper.queryProcessFlowDtsByProcessId(processId);
    }
    @Override
    public Integer queryFlowDtsMaxSortByProcessId(String processId) {
        Integer i = processFlowDetailsMapper.queryFlowDtsMaxSortByProcessId(processId);
        if(i==null) i=0;
        return i ;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public synchronized int reloadFlowSort(List<ChangeProcessFlowSortDto> changeProcessFlowSortDtos) {
        int i = processFlowDetailsMapper.updateBatch(changeProcessFlowSortDtos);
        if(i<=0)
            throw new BussinessException(ErrorCode.DATA_UPDATA_FAIL);
        return i;
    }

    @Override
    @Transactional(rollbackFor = Exception.class,propagation = Propagation.REQUIRED)
    public int del(String Id) {
        Integer i =  processDetailsMapper.selectCountByFlowDtId(Id);
        if(i>0)
            throw new BussinessException(ErrorCode.PROCESS_FLOW_DTS_IS_NOT_NULL);
        return processFlowDetailsMapper.deleteByPrimaryKey(Id);
    }
}
