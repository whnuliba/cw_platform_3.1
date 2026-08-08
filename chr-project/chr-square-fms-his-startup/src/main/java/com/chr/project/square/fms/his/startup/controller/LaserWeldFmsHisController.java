package com.chr.project.square.fms.his.startup.controller;

import com.chr.base.BaseController;
import com.chr.project.square.fms.his.entity.LaserWeldFmsHis;
import com.chr.project.square.fms.his.service.LaserWeldFmsHisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("laserweldfmshis")
public class LaserWeldFmsHisController extends BaseController<LaserWeldFmsHisService, LaserWeldFmsHis> {

    @Autowired
    private LaserWeldFmsHisService laserweldService;

    @Override
    protected LaserWeldFmsHisService service() {
        return laserweldService;
    }
}
