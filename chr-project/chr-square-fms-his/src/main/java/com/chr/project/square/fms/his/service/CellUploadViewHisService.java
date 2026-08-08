package com.chr.project.square.fms.his.service;

import com.chr.base.BaseService;
import com.chr.project.square.fms.his.entity.CellProductProcessViewHis;
import com.chr.project.square.fms.his.entity.CellUploadView;

import java.util.List;

public interface CellUploadViewHisService extends BaseService<CellUploadView> {
    List<CellProductProcessViewHis> selectCellProcessByCode(String cellBarCode);
}
