package com.chr.project.square.fms.his.startup.controller;

import com.chr.base.BaseController;
import com.chr.project.square.fms.his.entity.OutFlowInfo1FmsHis;
import com.chr.project.square.fms.his.service.OutFlowInfo1FmsHisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("outflowinfo1fmshis")
public class OutFlowInfo1FmsHisController extends BaseController<OutFlowInfo1FmsHisService, OutFlowInfo1FmsHis> {

    @Autowired
    private OutFlowInfo1FmsHisService outflowinfo1fmshisService;

    @Override
    protected OutFlowInfo1FmsHisService service() {
        return outflowinfo1fmshisService;
    }
}
