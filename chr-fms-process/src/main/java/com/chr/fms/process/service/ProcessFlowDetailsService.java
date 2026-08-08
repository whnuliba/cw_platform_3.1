package com.chr.fms.process.service;

import com.chr.base.BaseService;
import com.chr.fms.process.dto.ChangeProcessFlowSortDto;
import com.chr.fms.process.dto.ProcessDtsDto;
import com.chr.fms.process.entity.ProcessFlowDetails;

import java.util.List;

/**
 * @author wanghao
 * @date 2021/6/22 10:19
 * VERSION 1.0
 */
public interface ProcessFlowDetailsService extends BaseService<ProcessFlowDetails> {
    List<ProcessDtsDto> queryProcessFlowDtsByProcessId(String processId);
    Integer queryFlowDtsMaxSortByProcessId(String processId);
     int reloadFlowSort(List<ChangeProcessFlowSortDto> changeProcessFlowSortDtos);
}
