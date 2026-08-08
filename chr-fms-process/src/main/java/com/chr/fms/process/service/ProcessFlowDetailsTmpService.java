package com.chr.fms.process.service;

import com.chr.base.BaseService;
import com.chr.common.result.Result;
import com.chr.fms.process.dto.ChangeProcessFlowSortDto;
import com.chr.fms.process.dto.ProcessDtsDto;
import com.chr.fms.process.entity.ProcessFlowDetailsTmp;
import com.chr.fms.process.pojo.SkipProcessPo;

import java.util.List;

/**
 * @author wanghao
 * @date 2021/6/22 10:19
 * VERSION 1.0
 */
public interface ProcessFlowDetailsTmpService extends BaseService<ProcessFlowDetailsTmp> {
    List<ProcessDtsDto> queryProcessFlowDtsByProcessId(String processId);
    Integer queryFlowDtsMaxSortByProcessId(String processId);
     int reloadFlowSort(List<ChangeProcessFlowSortDto> changeProcessFlowSortDtos);
    int updateSkipProcessByIdAndState(SkipProcessPo data);

    Result createOrUpdateDts(List<ProcessFlowDetailsTmp> flowDetailsTmps);
}
