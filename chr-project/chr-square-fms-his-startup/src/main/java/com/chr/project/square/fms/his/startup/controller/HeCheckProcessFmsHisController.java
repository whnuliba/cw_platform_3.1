package com.chr.project.square.fms.his.startup.controller;

import com.chr.base.BaseController;
import com.chr.project.square.fms.his.entity.HeCheckProcessFmsHis;
import com.chr.project.square.fms.his.service.HeCheckProcessFmsHisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("hecheckprocessfmshis")
public class HeCheckProcessFmsHisController extends BaseController<HeCheckProcessFmsHisService, HeCheckProcessFmsHis> {

    @Autowired
    private HeCheckProcessFmsHisService hecheckprocessService;

    @Override
    protected HeCheckProcessFmsHisService service() {
        return hecheckprocessService;
    }
}
