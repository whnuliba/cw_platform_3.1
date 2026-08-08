package com.chr.project.square.fms.his.startup.controller;

import com.chr.base.BaseController;
import com.chr.project.square.fms.his.entity.SOCResultFmsHis;
import com.chr.project.square.fms.his.service.SOCResultFmsHisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("socresultfmshis")
public class SOCResultFmsHisController extends BaseController<SOCResultFmsHisService, SOCResultFmsHis> {

    @Autowired
    private SOCResultFmsHisService socresultfmshisService;

    @Override
    protected SOCResultFmsHisService service() {
        return socresultfmshisService;
    }
}
