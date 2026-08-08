package com.chr.fms.process.mapper;

import com.chr.base.BaseMapper;
import com.chr.fms.process.dto.ProcessDetailsDto;
import com.chr.fms.process.entity.ProcessFlow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface ProcessFlowMapper extends BaseMapper<ProcessFlow> {
    ProcessFlow selectByCellTypeId(String cellId,Integer flowType);
    ProcessFlow selectByFlowCode(String flowCode);
    int updateProcessFlowChangeTypeById(String id,Integer changeType);
    int updateProcessFlowStatusById(@Param("id") String id,@Param("changeType") Integer changeType,@Param("state") Integer state);
    String findProcessContentByFlow(@Param("flowCode") String flowCode,@Param("processCode") String processCode);
    ProcessFlow findProcessFlowCellType(@Param("cellType") String cellType,@Param("flowType") Integer flowType);


    List<ProcessDetailsDto>  findProcessContentByMultiProcessAndFlow(@Param("flowCode") String flowCode, @Param("list") List<String> list);
}