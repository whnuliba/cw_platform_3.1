package com.chr.project.square.fms.service;

import com.chr.base.BaseService;
import com.chr.common.result.Result;
import com.chr.project.square.fms.entity.CancelCellFilterInfo;

import java.util.List;

/**
 * @author wanghao
 * @date 2021/8/16 9:36
 * VERSION 1.0
 */
public interface CancelCellFilterInfoService extends BaseService<CancelCellFilterInfo> {
    Result batchSave(List<CancelCellFilterInfo> cancelCellFilterInfoList);
}
