package com.chr.project.square.fms.his.startup.controller;

import com.chr.base.BaseController;
import com.chr.project.square.fms.his.entity.PointsForResultDtsFmsHis;
import com.chr.project.square.fms.his.service.PointsForResultDtsFmsHisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("pointsforresultdtsfmshis")
public class PointsForResultDtsFmsHisController extends BaseController<PointsForResultDtsFmsHisService, PointsForResultDtsFmsHis> {

    @Autowired
    private PointsForResultDtsFmsHisService pointsforresultdtsfmshisService;

    @Override
    protected PointsForResultDtsFmsHisService service() {
        return pointsforresultdtsfmshisService;
    }
}
