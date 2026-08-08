package com.chr.project.square.fms.service;

import com.chr.base.BaseService;
import com.chr.project.square.fms.dto.ChangeProcessFlowSortDto;
import com.chr.project.square.fms.dto.ProcessDtsDto;
import com.chr.project.square.fms.entity.ProcessFlowDetailsTmp;
import com.chr.project.square.fms.pojo.SkipProcessPo;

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
}
