package com.chr.project.square.fms.service;

import com.chr.base.BaseLongService;
import com.chr.base.BaseService;
import com.chr.project.square.fms.entity.CellMainData;

import java.util.List;

/**
 * @author wanghao
 * @date 2021/6/22 10:19
 * VERSION 1.0
 */
public interface CellMainDataService extends BaseLongService<CellMainData> {
    List<CellMainData> selectCellAll();
    CellMainData selectCellMainById(Long id);
}
