package com.chr.fms.process.service;

import com.chr.base.BaseService;
import com.chr.fms.process.entity.ProcessDetails;

/**
 * @author wanghao
 * @date 2021/6/22 10:19
 * VERSION 1.0
 */
public interface ProcessDetailsService extends BaseService<ProcessDetails> {
    ProcessDetails selectByFlowDtId(String flowDtId);
    ProcessDetails selectByProcessId(String processId,String flowDtId);

}
