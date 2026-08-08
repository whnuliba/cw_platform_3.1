package com.chr.project.square.fms.service;

import com.chr.base.BaseService;
import com.chr.project.square.fms.dto.ChangeProcessFlowSortDto;
import com.chr.project.square.fms.dto.ProcessDtsDto;
import com.chr.project.square.fms.entity.ProcessFlowDetails;
import com.chr.project.square.fms.entity.ProcessFlowDetailsHis;

import java.util.List;

/**
 * @author wanghao
 * @date 2021/6/22 10:19
 * VERSION 1.0
 */
public interface ProcessFlowDetailsHisService extends BaseService<ProcessFlowDetailsHis> {
    List<ProcessDtsDto> queryProcessFlowDtsByProcessId(String processId);
    Integer queryFlowDtsMaxSortByProcessId(String processId);
}
