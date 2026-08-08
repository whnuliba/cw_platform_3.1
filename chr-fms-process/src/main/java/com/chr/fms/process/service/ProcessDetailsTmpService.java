package com.chr.fms.process.service;

import com.chr.base.BaseService;
import com.chr.fms.process.entity.ProcessDetailsTmp;

/**
 * @author wanghao
 * @date 2021/6/22 10:19
 * VERSION 1.0
 */
public interface ProcessDetailsTmpService extends BaseService<ProcessDetailsTmp> {
    ProcessDetailsTmp selectByFlowDtId(String flowDtId);
}
