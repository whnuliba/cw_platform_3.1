package com.chr.project.square.fms.service;

import com.chr.common.result.Result;
import com.chr.project.square.fms.entity.CellUploadView;
import com.chr.project.square.fms.entity.InoutFlowBase;
import com.chr.project.square.fms.entity.InoutFlowInfo;

import java.util.List;

/**
 * ClassName InoutFlowInfoService
 * Description
 * Create by 王浩
 * Date 2021/7/2 13:39
 */
public interface InoutFlowInfoService {
    int save(InoutFlowInfo inoutFlowInfo);
    int save(InoutFlowInfo inoutFlowInfo, List<CellUploadView> cellUploadViews);
    Result<Integer> saveInOut(InoutFlowBase inoutFlowBase);
    Result<Integer> batchSave(List<InoutFlowBase> list);
}
