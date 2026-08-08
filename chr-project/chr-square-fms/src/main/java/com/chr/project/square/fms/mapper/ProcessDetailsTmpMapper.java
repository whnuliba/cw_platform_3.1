package com.chr.project.square.fms.mapper;

import com.chr.base.BaseMapper;
import com.chr.project.square.fms.entity.ProcessDetails;
import com.chr.project.square.fms.entity.ProcessDetailsHis;
import com.chr.project.square.fms.entity.ProcessDetailsTmp;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface ProcessDetailsTmpMapper extends BaseMapper<ProcessDetailsTmp> {
    int updateByPrimaryKeyWithBLOBs(ProcessDetailsTmp record);
    int deleteByFlowDtId(String flowDtId);
    Integer selectCountByFlowDtId(String flowDtId);
    ProcessDetailsTmp selectByFlowDtId(String flowDtId);
    List<ProcessDetailsTmp> queryProcessDtsByFlowDtsId(List<String> list);
    int deleteProcessDtsByFlowDtsId(List<String> list);
    int insertBatch(List<ProcessDetails> list);

}