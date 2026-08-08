package com.cw.workflow.controller;

import com.chr.base.BaseController;
import com.cw.workflow.model.CwWfDocApproveCrt;
import com.cw.workflow.service.CwWfDocApproveCrtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: wanghao
 * @Description: CwWfDocApproveCrtController
 * @Date: Create in 9:34 2023/10/31
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@RestController
@RequestMapping("wf-doc-approve-crtl")
public class CwWfDocApproveCrtController extends WfBaseController<CwWfDocApproveCrtService, CwWfDocApproveCrt> {
    @Autowired
    private CwWfDocApproveCrtService cwWfDocApproveCrtService;
    @Override
    protected CwWfDocApproveCrtService service() {
        return cwWfDocApproveCrtService;
    }
}
