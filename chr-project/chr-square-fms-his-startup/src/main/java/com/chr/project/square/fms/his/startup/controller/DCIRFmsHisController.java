package com.chr.project.square.fms.his.startup.controller;

import com.chr.base.BaseController;
import com.chr.project.square.fms.his.entity.DCIRFmsHis;
import com.chr.project.square.fms.his.service.DCIRFmsHisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("dcirfmshis")
public class DCIRFmsHisController extends BaseController<DCIRFmsHisService, DCIRFmsHis> {

    @Autowired
    private DCIRFmsHisService dcirService;

    @Override
    protected DCIRFmsHisService service() {
        return dcirService;
    }
}
