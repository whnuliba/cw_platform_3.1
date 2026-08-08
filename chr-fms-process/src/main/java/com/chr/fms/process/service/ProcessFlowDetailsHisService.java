package com.chr.fms.process.service;

import com.chr.base.BaseService;
import com.chr.fms.process.dto.ProcessDtsDto;
import com.chr.fms.process.entity.ProcessFlowDetailsHis;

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
