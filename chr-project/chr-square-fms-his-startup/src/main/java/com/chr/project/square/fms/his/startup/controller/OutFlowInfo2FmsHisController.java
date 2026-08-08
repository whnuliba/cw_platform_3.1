package com.chr.project.square.fms.his.startup.controller;

import com.chr.base.BaseController;
import com.chr.project.square.fms.his.entity.OutFlowInfo2FmsHis;
import com.chr.project.square.fms.his.service.OutFlowInfo2FmsHisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("outflowinfo2fmshis")
public class OutFlowInfo2FmsHisController extends BaseController<OutFlowInfo2FmsHisService, OutFlowInfo2FmsHis> {

    @Autowired
    private OutFlowInfo2FmsHisService outflowinfo2fmshisService;

    @Override
    protected OutFlowInfo2FmsHisService service() {
        return outflowinfo2fmshisService;
    }
}
