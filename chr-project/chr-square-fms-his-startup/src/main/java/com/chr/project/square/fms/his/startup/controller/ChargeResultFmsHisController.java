package com.chr.project.square.fms.his.startup.controller;

import com.chr.base.BaseController;
import com.chr.project.square.fms.his.entity.ChargeResultFmsHis;
import com.chr.project.square.fms.his.service.ChargeResultFmsHisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("chargeresultfmshis")
public class ChargeResultFmsHisController extends BaseController<ChargeResultFmsHisService, ChargeResultFmsHis> {

    @Autowired
    private ChargeResultFmsHisService chargeresultService;

    @Override
    protected ChargeResultFmsHisService service() {
        return chargeresultService;
    }

//    @Override
//    @PostMapping("guest/list")
//    public ResponseEntity<Page> list(Page<ChargeResultFmsHis> data) {
//        return super.list(data);
//    }
}
