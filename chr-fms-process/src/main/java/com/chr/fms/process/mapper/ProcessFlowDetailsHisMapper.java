package com.chr.fms.process.mapper;

import com.chr.base.BaseMapper;
import com.chr.fms.process.dto.ProcessDtsDto;
import com.chr.fms.process.entity.ProcessFlowDetails;
import com.chr.fms.process.entity.ProcessFlowDetailsHis;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface ProcessFlowDetailsHisMapper  extends BaseMapper<ProcessFlowDetailsHis> {
    int insertBatch(List<ProcessFlowDetails> list);
    List<ProcessDtsDto> queryProcessFlowDtsByProcessId(String processId);
    Integer queryFlowDtsMaxSortByProcessId(String processId);
    Integer  queryFlowDtsCountByProcessId(String flowId);
    List<ProcessFlowDetails> queryFlowDtsByFlowId(String flowId);
}