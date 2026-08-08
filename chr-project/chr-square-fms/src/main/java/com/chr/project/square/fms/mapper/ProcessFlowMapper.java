package com.chr.project.square.fms.mapper;

import com.chr.base.BaseMapper;
import com.chr.project.square.fms.dto.ProcessDetailsDto;
import com.chr.project.square.fms.entity.ProcessFlow;
import com.chr.project.square.fms.entity.ProcessFlowTmp;
import com.chr.project.square.fms.entity.ProcessFlowView;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface ProcessFlowMapper extends BaseMapper<ProcessFlow> {
    ProcessFlow selectByCellTypeId(Long cellId,Integer flowType);
    ProcessFlow selectByFlowCode(String flowCode);
    int updateProcessFlowChangeTypeById(String id,Integer changeType);
    int updateProcessFlowStatusById(@Param("id") String id,@Param("changeType") Integer changeType,@Param("state") Integer state);
    String findProcessContentByFlow(@Param("flowCode") String flowCode,@Param("processCode") String processCode);
    ProcessFlow findProcessFlowCellType(@Param("cellType") String cellType,@Param("flowType") Integer flowType);


    List<ProcessDetailsDto>  findProcessContentByMultiProcessAndFlow(@Param("flowCode") String flowCode, @Param("list") List<String> list);
}