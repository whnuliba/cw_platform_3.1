package com.chr.project.square.fms.his.startup.controller;

import com.chr.base.BaseController;
import com.chr.project.square.fms.his.entity.OutFlowInfo4FmsHis;
import com.chr.project.square.fms.his.service.OutFlowInfo4FmsHisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("outflowinfo4fmshis")
public class OutFlowInfo4FmsHisController extends BaseController<OutFlowInfo4FmsHisService, OutFlowInfo4FmsHis> {

    @Autowired
    private OutFlowInfo4FmsHisService outflowinfo4fmshisService;

    @Override
    protected OutFlowInfo4FmsHisService service() {
        return outflowinfo4fmshisService;
    }
}
