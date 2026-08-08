package com.chr.project.square.fms.mapper;

import com.chr.project.square.fms.entity.ProcessFlowView;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProcessFlowViewMapper {
    List<ProcessFlowView> selectByCellTypeId(Long cellTypeId,Integer flowType);
    List<ProcessFlowView> selectByCellType(String cellType,Integer flowType);
    List<ProcessFlowView> selectTmpByCellTypeId(Long cellTypeId,Integer flowType);

}