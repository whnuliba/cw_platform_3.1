package com.cw.workflow.service;

import com.chr.base.BaseService;
import com.chr.common.result.Result;
import com.cw.workflow.model.CwWfDocApprove;

/**
 * @Author: wanghao
 * @Description: CwWfDocApproveService
 * @Date: Create in 9:04 2023/10/31
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
public interface CwWfDocApproveService extends BaseService<CwWfDocApprove> {
    CwWfDocApprove selectByDocNo(String docNo);
    Result createForm(CwWfDocApprove cwWfDocApprove);

    Result submitFlow(CwWfDocApprove cwWfDocApprove);

    CwWfDocApprove queryById(String id);
}
