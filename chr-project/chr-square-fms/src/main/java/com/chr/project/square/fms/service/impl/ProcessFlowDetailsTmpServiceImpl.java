package com.chr.project.square.fms.service.impl;

import com.chr.base.BaseServiceImpl;
import com.chr.common.ErrorCode;
import com.chr.common.exception.BussinessException;
import com.chr.project.square.fms.dto.ChangeProcessFlowSortDto;
import com.chr.project.square.fms.dto.ProcessDtsDto;
import com.chr.project.square.fms.entity.ProcessFlowDetails;
import com.chr.project.square.fms.entity.ProcessFlowDetailsTmp;
import com.chr.project.square.fms.mapper.ProcessDetailsTmpMapper;
import com.chr.project.square.fms.mapper.ProcessFlowDetailsTmpMapper;
import com.chr.project.square.fms.pojo.SkipProcessPo;
import com.chr.project.square.fms.service.ProcessFlowDetailsTmpService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author wanghao
 * @date 2021/6/22 10:20
 * VERSION 1.0
 */
@Service
public class ProcessFlowDetailsTmpServiceImpl extends BaseServiceImpl<ProcessFlowDetailsTmpMapper, ProcessFlowDetailsTmp> implements ProcessFlowDetailsTmpService {
    @Autowired
    private ProcessFlowDetailsTmpMapper processFlowDetailsTmpMapper;
    @Autowired
    private ProcessDetailsTmpMapper processDetailsTmpMapper;
    @Override
    protected ProcessFlowDetailsTmpMapper mapper() {
        return processFlowDetailsTmpMapper;
    }
    @Override
    protected ProcessFlowDetailsTmp defaultModel() {
        return new ProcessFlowDetailsTmp();
    }
    @Override
    public List<ProcessDtsDto> queryProcessFlowDtsByProcessId(String processId) {
        return processFlowDetailsTmpMapper.queryProcessFlowDtsByProcessId(processId);
    }
    @Override
    public Integer queryFlowDtsMaxSortByProcessId(String processId) {
        Integer i = processFlowDetailsTmpMapper.queryFlowDtsMaxSortByProcessId(processId);
        if(i==null) i=0;
        return i ;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public synchronized int reloadFlowSort(List<ChangeProcessFlowSortDto> changeProcessFlowSortDtos) {
        int i = processFlowDetailsTmpMapper.updateBatch(changeProcessFlowSortDtos);
        if(i<=0)
            throw new BussinessException(ErrorCode.DATA_UPDATA_FAIL);
        return i;
    }

    @Override
    public int updateSkipProcessByIdAndState(SkipProcessPo data) {
        return processFlowDetailsTmpMapper.updateSkipProcessByIdAndState(data.getId(),data.getStatus(),data.getState());
    }

    @Override
    @Transactional(rollbackFor = Exception.class,propagation = Propagation.REQUIRED)
    public int del(String Id) {
        Integer i =  processDetailsTmpMapper.selectCountByFlowDtId(Id);
        if(i>0){
             i =processDetailsTmpMapper.deleteByFlowDtId(Id);
             if(i<=0)
                 throw new BussinessException(ErrorCode.UPDATE_DATA_EXCEPTION);
        }
        //throw new BussinessException(ErrorCode.PROCESS_FLOW_DTS_IS_NOT_NULL);
        //同步删除工艺参数

        ProcessFlowDetailsTmp processFlowDetailsTmp = processFlowDetailsTmpMapper.selectByPrimaryKey(Id);
        if(processFlowDetailsTmp==null)
            throw new BussinessException(ErrorCode.PROCESS_FLOW_DTS_IS_NULL);
         i = processFlowDetailsTmpMapper.deleteByPrimaryKey(Id);
        if(i<=0)
            throw new BussinessException(ErrorCode.UPDATE_DATA_EXCEPTION);
        List<ProcessFlowDetailsTmp> flowList = processFlowDetailsTmpMapper.queryFlowDtsByFlowId(processFlowDetailsTmp.getFlowId());
        List<ChangeProcessFlowSortDto> list = new ArrayList<>();
        for(int j =0;j<flowList.size();j++){
            ChangeProcessFlowSortDto changeProcessFlowSortDto = new ChangeProcessFlowSortDto();
            changeProcessFlowSortDto.setFlowSort(j+1);
            changeProcessFlowSortDto.setId(flowList.get(j).getId());
            list.add(changeProcessFlowSortDto);
        }
        if(list.size()>0){
            i = processFlowDetailsTmpMapper.updateBatch(list);
            if(i<=0)
                throw new BussinessException(ErrorCode.DATA_UPDATA_FAIL);
        }
        return i;
    }

    @Override
    public int save(ProcessFlowDetailsTmp processFlowDetailsTmp) {
        String flowId =processFlowDetailsTmp.getFlowId();
         List<ProcessFlowDetailsTmp>  processFlowDetailsTmps = processFlowDetailsTmpMapper.queryFlowDtsByFlowId(flowId);
        List<String> processIds = null;
         if(processFlowDetailsTmps!=null && processFlowDetailsTmps.size()>0){
             processIds = processFlowDetailsTmps.stream().map(c->c.getProcessId()).collect(Collectors.toList());
             if(processIds!=null && processIds.contains(processFlowDetailsTmp.getProcessId()))
             {
                 throw new BussinessException("已经存在相同的工艺编ID是"+processFlowDetailsTmp.getProcessId());
             }
         }
        return super.save(processFlowDetailsTmp);
    }
}
