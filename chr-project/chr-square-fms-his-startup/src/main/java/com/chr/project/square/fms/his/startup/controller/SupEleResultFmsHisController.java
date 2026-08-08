package com.chr.project.square.fms.his.startup.controller;

import com.chr.base.BaseController;
import com.chr.project.square.fms.his.entity.SupEleResultFmsHis;
import com.chr.project.square.fms.his.service.SupEleResultFmsHisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("supeleresultfmshis")
public class SupEleResultFmsHisController extends BaseController<SupEleResultFmsHisService, SupEleResultFmsHis> {

    @Autowired
    private SupEleResultFmsHisService supeleresultfmshisService;

    @Override
    protected SupEleResultFmsHisService service() {
        return supeleresultfmshisService;
    }
}
