package com.chr.project.square.fms.controller;

import com.chr.base.BaseController;
import com.chr.base.BaseLongController;
import com.chr.project.square.fms.common.FmsUrlConstant;
import com.chr.project.square.fms.entity.FmsSubmitWorkToSap;
import com.chr.project.square.fms.entity.FmsToMesInter;
import com.chr.project.square.fms.service.FmsSubmitWorkToSapService;
import com.chr.project.square.fms.service.FmsToMesInterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping(FmsUrlConstant.FMS_SUBMIT_WORK_TO_SAP_ROOT)
public class FmsSubmitWorkToSapController extends BaseLongController<FmsSubmitWorkToSapService, FmsSubmitWorkToSap> {
    @Autowired
    private FmsSubmitWorkToSapService fmsToMesInterService;
    
    @Override
    protected FmsSubmitWorkToSapService service() {
        return fmsToMesInterService;
    }
}
