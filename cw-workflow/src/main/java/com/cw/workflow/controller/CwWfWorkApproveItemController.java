package com.cw.workflow.controller;

import com.chr.base.BaseController;
import com.cw.workflow.model.CwWfWorkApproveItem;
import com.cw.workflow.service.CwWfWorkApproveItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: wanghao
 * @Description: CwWfWorkApproveItemController
 * @Date: Create in 9:35 2023/10/31
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@RestController
@RequestMapping("wf-work-approve-item")
public class CwWfWorkApproveItemController extends WfBaseController<CwWfWorkApproveItemService, CwWfWorkApproveItem> {

    @Autowired
    private CwWfWorkApproveItemService cwWfWorkApproveItemService;
    @Override
    protected CwWfWorkApproveItemService service() {
        return cwWfWorkApproveItemService;
    }
}
