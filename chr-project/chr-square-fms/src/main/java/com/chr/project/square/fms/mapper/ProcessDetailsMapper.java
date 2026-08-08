package com.chr.project.square.fms.mapper;

import com.chr.base.BaseMapper;
import com.chr.project.square.fms.entity.ProcessDetails;
import com.chr.project.square.fms.entity.ProcessDetailsTmp;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface ProcessDetailsMapper extends BaseMapper<ProcessDetails> {
    int updateByPrimaryKeyWithBLOBs(ProcessDetails record);
    int deleteByFlowDtId(String flowDtId);
    Integer selectCountByFlowDtId(String flowDtId);
    int insertBatch(List<ProcessDetails> list);
    List<ProcessDetails> queryProcessDtsByFlowDtsId(List<String> list);
    int deleteProcessDtsByFlowDtsId(List<String> list);
    ProcessDetails selectByFlowDtId(String flowDtId);
}