package com.chr.project.square.fms.mapper;

import com.chr.base.BaseLongMapper;
import com.chr.base.BaseMapper;
import com.chr.project.square.fms.entity.CellMainData;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface CellMainDataMapper  extends BaseLongMapper<CellMainData> {
     CellMainData  selectByCellType(String cellType);
     List<CellMainData> selectCellAll();
}