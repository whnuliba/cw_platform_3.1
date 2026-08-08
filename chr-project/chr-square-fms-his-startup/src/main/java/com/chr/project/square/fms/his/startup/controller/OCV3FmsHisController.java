package com.chr.project.square.fms.his.startup.controller;

import com.chr.base.BaseController;
import com.chr.project.square.fms.his.entity.OCV3FmsHis;
import com.chr.project.square.fms.his.service.OCV3FmsHisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("ocv3fmshis")
public class OCV3FmsHisController extends BaseController<OCV3FmsHisService, OCV3FmsHis> {

    @Autowired
    private OCV3FmsHisService ocv3fmshisService;

    @Override
    protected OCV3FmsHisService service() {
        return ocv3fmshisService;
    }
}
