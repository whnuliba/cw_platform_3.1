package com.chr.project.square.fms.his.startup.controller;

import com.chr.base.BaseController;
import com.chr.project.square.fms.his.entity.SupEleResultDtsFmsHis;
import com.chr.project.square.fms.his.service.SupEleResultDtsFmsHisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("supeleresultdtsfmshis")
public class SupEleResultDtsFmsHisController extends BaseController<SupEleResultDtsFmsHisService, SupEleResultDtsFmsHis> {

    @Autowired
    private SupEleResultDtsFmsHisService supeleresultdtsfmshisService;

    @Override
    protected SupEleResultDtsFmsHisService service() {
        return supeleresultdtsfmshisService;
    }
}
