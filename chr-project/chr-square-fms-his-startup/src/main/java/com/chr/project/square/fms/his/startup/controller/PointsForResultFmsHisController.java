package com.chr.project.square.fms.his.startup.controller;

import com.chr.base.BaseController;
import com.chr.project.square.fms.his.entity.PointsForResultFmsHis;
import com.chr.project.square.fms.his.service.PointsForResultFmsHisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("pointsforresultfmshis")
public class PointsForResultFmsHisController extends BaseController<PointsForResultFmsHisService, PointsForResultFmsHis> {

    @Autowired
    private PointsForResultFmsHisService pointsforresultfmshisService;

    @Override
    protected PointsForResultFmsHisService service() {
        return pointsforresultfmshisService;
    }
}
