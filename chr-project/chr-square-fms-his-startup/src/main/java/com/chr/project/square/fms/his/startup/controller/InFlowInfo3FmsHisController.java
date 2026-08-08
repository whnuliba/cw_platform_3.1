package com.chr.project.square.fms.his.startup.controller;

import com.chr.base.BaseController;
import com.chr.project.square.fms.his.entity.InFlowInfo3FmsHis;
import com.chr.project.square.fms.his.service.InFlowInfo3FmsHisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("inflowinfo3fmshis")
public class InFlowInfo3FmsHisController extends BaseController<InFlowInfo3FmsHisService, InFlowInfo3FmsHis> {

    @Autowired
    private InFlowInfo3FmsHisService inflowinfo3fmshisService;

    @Override
    protected InFlowInfo3FmsHisService service() {
        return inflowinfo3fmshisService;
    }
}
