package com.cw.workflow.controller;

import com.chr.base.BaseController;
import com.cw.workflow.model.CwWfDocApproveArch;
import com.cw.workflow.service.CwWfDocApproveArchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


/**
 * @Author: wanghao
 * @Description: CwWfDocApproveArchController
 * @Date: Create in 9:34 2023/10/31
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@RestController
@RequestMapping("wf-arch")
public class CwWfDocApproveArchController extends WfBaseController<CwWfDocApproveArchService, CwWfDocApproveArch> {

    @Autowired
    private CwWfDocApproveArchService cwWfDocApproveArchService;
    @Override
    protected CwWfDocApproveArchService service() {
        return cwWfDocApproveArchService;
    }
}
