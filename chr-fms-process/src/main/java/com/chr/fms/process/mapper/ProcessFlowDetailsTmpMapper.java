package com.chr.fms.process.mapper;

import com.chr.base.BaseMapper;
import com.chr.fms.process.dto.ChangeProcessFlowSortDto;
import com.chr.fms.process.dto.ProcessDtsDto;
import com.chr.fms.process.entity.ProcessFlowDetails;
import com.chr.fms.process.entity.ProcessFlowDetailsTmp;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface ProcessFlowDetailsTmpMapper  extends BaseMapper<ProcessFlowDetailsTmp> {
    List<ProcessDtsDto> queryProcessFlowDtsByProcessId(String processId);
    Integer queryFlowDtsMaxSortByProcessId(String processId);
    Integer  queryFlowDtsCountByProcessId(String flowId);
    int deleteByFlowId(String flowId);
    int updateBatch(List<ChangeProcessFlowSortDto> list);
    int insertBatch(List<ProcessFlowDetails> list);
    List<ProcessFlowDetailsTmp> queryFlowDtsByFlowId(String flowId);
    int updateSkipProcessByIdAndState(String id,Integer status,Integer state);
}