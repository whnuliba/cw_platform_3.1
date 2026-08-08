package com.chr.project.square.fms.his.startup.controller;

import com.chr.base.BaseController;
import com.chr.project.square.fms.his.entity.InFlowInfo5FmsHis;
import com.chr.project.square.fms.his.service.InFlowInfo5FmsHisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("inflowinfo5fmshis")
public class InFlowInfo5FmsHisController extends BaseController<InFlowInfo5FmsHisService, InFlowInfo5FmsHis> {

    @Autowired
    private InFlowInfo5FmsHisService inflowinfo5fmshisService;

    @Override
    protected InFlowInfo5FmsHisService service() {
        return inflowinfo5fmshisService;
    }
}
