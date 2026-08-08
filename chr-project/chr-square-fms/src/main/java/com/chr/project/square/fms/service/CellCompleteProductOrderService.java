package com.chr.project.square.fms.service;

import com.chr.common.result.Page;
import com.chr.project.square.fms.dto.CellCompleteProductOrderDto;
import com.chr.project.square.fms.entity.CellCompleteProductOrder;

import java.util.List;

public interface CellCompleteProductOrderService {
    int batchInsert(List<CellCompleteProductOrder> list) throws Exception;
    List<CellCompleteProductOrder> selectByCellList(List<String> list);
    int selectCountByCellList(List<String> list);
    Page<CellCompleteProductOrder> getPages(Page<CellCompleteProductOrderDto> page);
    int deleteByCellArray(String ... list);
    int deleteByCellList(List<String> list);
    List<CellCompleteProductOrder> selectLineAndOrderByCellList(List<String> list);
    int deleteByCreateTime(String time);
}
