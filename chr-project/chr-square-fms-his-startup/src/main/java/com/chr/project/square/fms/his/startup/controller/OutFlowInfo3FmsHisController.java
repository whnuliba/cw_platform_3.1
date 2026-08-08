package com.chr.project.square.fms.his.startup.controller;

import com.chr.base.BaseController;
import com.chr.project.square.fms.his.entity.OutFlowInfo3FmsHis;
import com.chr.project.square.fms.his.service.OutFlowInfo3FmsHisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("outflowinfo3fmshis")
public class OutFlowInfo3FmsHisController extends BaseController<OutFlowInfo3FmsHisService, OutFlowInfo3FmsHis> {

    @Autowired
    private OutFlowInfo3FmsHisService outflowinfo3fmshisService;

    @Override
    protected OutFlowInfo3FmsHisService service() {
        return outflowinfo3fmshisService;
    }
}
