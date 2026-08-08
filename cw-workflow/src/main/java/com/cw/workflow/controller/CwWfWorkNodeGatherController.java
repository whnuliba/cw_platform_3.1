package com.cw.workflow.controller;

import com.chr.base.BaseController;
import com.cw.workflow.model.CwWfWorkNodeGather;
import com.cw.workflow.service.CwWfWorkNodeGatherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: wanghao
 * @Description: CwWfWorkNodeGatherController
 * @Date: Create in 9:35 2023/10/31
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@RestController
@RequestMapping("wf-work-node-gather")
public class CwWfWorkNodeGatherController extends WfBaseController<CwWfWorkNodeGatherService, CwWfWorkNodeGather> {
    @Autowired
    private CwWfWorkNodeGatherService cwWfWorkNodeGatherService;
    @Override
    protected CwWfWorkNodeGatherService service() {
        return cwWfWorkNodeGatherService;
    }
}
