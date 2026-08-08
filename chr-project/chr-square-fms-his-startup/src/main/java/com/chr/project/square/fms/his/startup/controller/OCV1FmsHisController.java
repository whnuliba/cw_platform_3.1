package com.chr.project.square.fms.his.startup.controller;

import com.chr.base.BaseController;
import com.chr.project.square.fms.his.entity.OCV1FmsHis;
import com.chr.project.square.fms.his.service.OCV1FmsHisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("ocv1fmshis")
public class OCV1FmsHisController extends BaseController<OCV1FmsHisService, OCV1FmsHis> {

    @Autowired
    private OCV1FmsHisService ocv1Service;

    @Override
    protected OCV1FmsHisService service() {
        return ocv1Service;
    }
}
