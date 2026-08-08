package com.chr.fms.process.mapper;

import com.chr.base.BaseMapper;
import com.chr.fms.process.entity.ProcessFlowTmp;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

@Mapper
@Repository
public interface ProcessFlowTmpMapper extends BaseMapper<ProcessFlowTmp> {
    ProcessFlowTmp selectByCellTypeId(String cellId,Integer flowType);
    ProcessFlowTmp selectByFlowCode(String flowCode);
    int updateProcessApprovalState(@Param("id") String id, @Param("status") Integer status, @Param("state") Integer state);
}