package com.chr.project.square.fms.mapper;

import com.chr.base.BaseMapper;
import com.chr.project.square.fms.entity.ProcessFlow;
import com.chr.project.square.fms.entity.ProcessFlowTmp;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

@Mapper
@Repository
public interface ProcessFlowTmpMapper extends BaseMapper<ProcessFlowTmp> {
    ProcessFlowTmp selectByCellTypeId(Long cellId,Integer flowType);
    ProcessFlowTmp selectByFlowCode(String flowCode);
    int updateProcessApprovalState(@Param("id") String id, @Param("status") Integer status, @Param("state") Integer state);
}