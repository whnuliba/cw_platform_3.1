package com.chr.project.square.fms.his.startup.controller;

import com.chr.base.BaseController;
import com.chr.project.square.fms.his.entity.CoatingProcessFmsHis;
import com.chr.project.square.fms.his.service.CoatingProcessFmsHisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("coatingprocessfmshis")
public class CoatingProcessFmsHisController extends BaseController<CoatingProcessFmsHisService, CoatingProcessFmsHis> {

    @Autowired
    private CoatingProcessFmsHisService coatingprocessService;

    @Override
    protected CoatingProcessFmsHisService service() {
        return coatingprocessService;
    }
}
