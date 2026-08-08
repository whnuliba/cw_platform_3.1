package com.chr.project.square.fms.his.startup.controller;

import com.chr.base.BaseController;
import com.chr.project.square.fms.his.entity.SOCResultDtsFmsHis;
import com.chr.project.square.fms.his.service.SOCResultDtsFmsHisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("socresultdtsfmshis")
public class SOCResultDtsFmsHisController extends BaseController<SOCResultDtsFmsHisService, SOCResultDtsFmsHis> {

    @Autowired
    private SOCResultDtsFmsHisService socresultdtsfmshisService;

    @Override
    protected SOCResultDtsFmsHisService service() {
        return socresultdtsfmshisService;
    }
}
