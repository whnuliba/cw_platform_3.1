package com.chr.project.square.fms.his.mapper;

import com.chr.project.square.fms.his.entity.CellProductProcessViewHis;
import com.chr.project.square.fms.his.entity.ProcessInfoHis;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface CellProductProcessViewHisMapper {
    int insert(CellProductProcessViewHis record);

    int insertSelective(CellProductProcessViewHis record);

    List<CellProductProcessViewHis> selectCellProcessByCode(String cellBarCode);

    List<ProcessInfoHis> selectByProcessCodes(List<String> list);
}
