package com.chr.project.square.fms.mapper;

import com.chr.base.BaseMapper;
import com.chr.project.square.fms.entity.CellStateCode;

import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface CellStateCodeMapper  extends BaseMapper<CellStateCode> {
    CellStateCode selectByCellStateValue(Integer stateValue);
    List<CellStateCode> selectAll();
}
