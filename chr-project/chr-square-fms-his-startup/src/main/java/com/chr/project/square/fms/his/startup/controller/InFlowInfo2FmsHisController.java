package com.chr.project.square.fms.his.startup.controller;

import com.chr.base.BaseController;
import com.chr.project.square.fms.his.entity.InFlowInfo2FmsHis;
import com.chr.project.square.fms.his.service.InFlowInfo2FmsHisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("inflowinfo2fmshis")
public class InFlowInfo2FmsHisController extends BaseController<InFlowInfo2FmsHisService, InFlowInfo2FmsHis> {

    @Autowired
    private InFlowInfo2FmsHisService inflowinfo2Service;

    @Override
    protected InFlowInfo2FmsHisService service() {
        return inflowinfo2Service;
    }
}
