package com.cw.workflow.service;

import com.chr.base.BaseService;
import com.chr.common.result.Result;
import com.cw.workflow.model.CwWfWorkApprove;
import com.cw.workflow.model.CwWfWorkNodeItem;

/**
 * @Author: wanghao
 * @Description: CwWfWorkApproveService
 * @Date: Create in 9:06 2023/10/31
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
public interface CwWfWorkApproveService   extends BaseService<CwWfWorkApprove> {
    /**
     * 发起审批
     * 文档ID 意见 必须填写 审批人员
     * @param approve
     * @return
     */
    Result doApprove(CwWfWorkApprove approve);

    Result approveDetails(String docId);

    CwWfWorkApprove queryById(String id);

    int queryCountWaitByUser(String currUser,String wtState);

    CwWfWorkNodeItem getNodeByExpress(CwWfWorkNodeItem node);

    CwWfWorkNodeItem getNodeByExpress(CwWfWorkNodeItem node,String params);



}
