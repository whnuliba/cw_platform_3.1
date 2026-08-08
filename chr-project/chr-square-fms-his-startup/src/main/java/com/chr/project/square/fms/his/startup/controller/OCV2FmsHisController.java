package com.chr.project.square.fms.his.startup.controller;

import com.chr.base.BaseController;
import com.chr.project.square.fms.his.entity.OCV2FmsHis;
import com.chr.project.square.fms.his.service.OCV2FmsHisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("ocv2fmshis")
public class OCV2FmsHisController extends BaseController<OCV2FmsHisService, OCV2FmsHis> {

    @Autowired
    private OCV2FmsHisService ocv2Service;

    @Override
    protected OCV2FmsHisService service() {
        return ocv2Service;
    }
}
