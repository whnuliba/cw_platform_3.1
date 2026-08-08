package com.cw.workflow.controller;

import com.chr.base.BaseController;
import com.cw.workflow.model.CwWfWorkNode;
import com.cw.workflow.service.CwWfWorkNodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: wanghao
 * @Description: CwWfWorkNodeController
 * @Date: Create in 9:36 2023/10/31
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@RestController
@RequestMapping("wf-work-node")
public class CwWfWorkNodeController extends WfBaseController<CwWfWorkNodeService, CwWfWorkNode> {
    @Autowired
    private CwWfWorkNodeService cwWfWorkNodeService;
    @Override
    protected CwWfWorkNodeService service() {
        return cwWfWorkNodeService;
    }
}
