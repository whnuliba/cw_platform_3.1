package com.chr.project.square.fms.his.startup.controller;

import com.chr.base.BaseController;
import com.chr.project.square.fms.his.entity.ChargeResultDtsFmsHis;
import com.chr.project.square.fms.his.service.ChargeResultDtsFmsHisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("chargeresultdtsfmshis")
public class ChargeResultDtsFmsHisController extends BaseController<ChargeResultDtsFmsHisService, ChargeResultDtsFmsHis> {

    @Autowired
    private ChargeResultDtsFmsHisService chargeResultDtsFmsHisService;

    @Override
    protected ChargeResultDtsFmsHisService service() {
        return chargeResultDtsFmsHisService;
    }
}
