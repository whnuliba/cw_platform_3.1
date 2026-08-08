package com.chr.project.square.fms.mapper;

import com.chr.base.BaseMapper;
import com.chr.common.result.Page;
import com.chr.project.square.fms.dto.CellCompleteProductOrderDto;
import com.chr.project.square.fms.entity.CellCompleteProductOrder;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface CellCompleteProductOrderMapper  extends BaseMapper<CellCompleteProductOrder> {
   int batchInsert(List<CellCompleteProductOrder> list);
   List<CellCompleteProductOrder> selectByCellList(List<String> list);
   int selectCountByCellList(List<String> list);
   List<CellCompleteProductOrder> getPageNew(Page<CellCompleteProductOrderDto> data);
   int getTotalNew(Page<CellCompleteProductOrderDto> data);
   int deleteByCellList(List<String> list);
   List<CellCompleteProductOrder> selectLineAndOrderByCellList(List<String> list);
   int deleteByCreateTime(String time);
}