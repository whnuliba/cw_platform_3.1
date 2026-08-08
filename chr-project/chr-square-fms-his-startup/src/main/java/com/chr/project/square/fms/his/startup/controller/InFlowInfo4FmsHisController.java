package com.chr.project.square.fms.his.startup.controller;

import com.chr.base.BaseController;
import com.chr.project.square.fms.his.entity.InFlowInfo4FmsHis;
import com.chr.project.square.fms.his.service.InFlowInfo4FmsHisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("inflowinfo4fmshis")
public class InFlowInfo4FmsHisController extends BaseController<InFlowInfo4FmsHisService, InFlowInfo4FmsHis> {

    @Autowired
    private InFlowInfo4FmsHisService inflowinfo4fmshisService;

    @Override
    protected InFlowInfo4FmsHisService service() {
        return inflowinfo4fmshisService;
    }
}
