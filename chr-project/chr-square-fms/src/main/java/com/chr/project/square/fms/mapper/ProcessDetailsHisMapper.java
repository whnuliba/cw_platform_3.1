package com.chr.project.square.fms.mapper;

import com.chr.base.BaseMapper;
import com.chr.project.square.fms.entity.ProcessDetails;
import com.chr.project.square.fms.entity.ProcessDetailsHis;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface ProcessDetailsHisMapper extends BaseMapper<ProcessDetailsHis>  {

    int insertBatch(List<ProcessDetails> list);

    ProcessDetailsHis selectByFlowDtId(String flowDtId);
}