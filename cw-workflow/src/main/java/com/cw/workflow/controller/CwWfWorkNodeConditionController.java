package com.cw.workflow.controller;

import com.chr.base.BaseController;
import com.cw.workflow.model.CwWfWorkNodeCondition;
import com.cw.workflow.service.CwWfWorkNodeConditionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: wanghao
 * @Description: CwWfWorkNodeConditionController
 * @Date: Create in 9:35 2023/10/31
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@RestController
@RequestMapping("wf-work-node-cond")
public class CwWfWorkNodeConditionController extends WfBaseController<CwWfWorkNodeConditionService, CwWfWorkNodeCondition> {

    @Autowired
    private CwWfWorkNodeConditionService cwWfWorkNodeConditionService;
    @Override
    protected CwWfWorkNodeConditionService service() {
        return cwWfWorkNodeConditionService;
    }
}
