package com.chr.fms.process.mapper;

import com.chr.fms.process.entity.ProcessFlowView;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProcessFlowViewMapper {
    List<ProcessFlowView> selectByCellTypeId(String cellTypeId,Integer flowType);
    List<ProcessFlowView> selectByCellType(String cellType,Integer flowType);
    List<ProcessFlowView> selectTmpByCellTypeId(String cellTypeId,Integer flowType);
    List<ProcessFlowView> selectByCellTypeAndFlowTypeAndProcessCode(String cellType,Integer flowType,String processCode);
    List<ProcessFlowView> selectByProcAndCellType(String cellType,Integer flowType,String processCode);
    List<ProcessFlowView> selectByProcAndCellTypeId(Long cellTypeId,Integer flowType,String processCode);


}