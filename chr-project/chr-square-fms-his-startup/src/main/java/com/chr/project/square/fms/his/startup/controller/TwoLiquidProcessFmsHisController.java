package com.chr.project.square.fms.his.startup.controller;

import com.chr.base.BaseController;
import com.chr.project.square.fms.his.entity.TwoLiquidProcessFmsHis;
import com.chr.project.square.fms.his.service.TwoLiquidProcessFmsHisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("twoliquidprocessfmshis")
public class TwoLiquidProcessFmsHisController extends BaseController<TwoLiquidProcessFmsHisService, TwoLiquidProcessFmsHis> {

    @Autowired
    private TwoLiquidProcessFmsHisService twoliquidprocessfmshisService;

    @Override
    protected TwoLiquidProcessFmsHisService service() {
        return twoliquidprocessfmshisService;
    }
}
