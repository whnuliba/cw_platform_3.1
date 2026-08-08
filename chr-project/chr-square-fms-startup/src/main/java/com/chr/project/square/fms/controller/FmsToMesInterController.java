package com.chr.project.square.fms.controller;

import com.chr.base.BaseController;
import com.chr.common.Request;
import com.chr.common.result.ResponseEntity;
import com.chr.project.square.fms.common.FmsUrlConstant;
import com.chr.project.square.fms.entity.FmsToMesInter;
import com.chr.project.square.fms.service.DeviceStateCodeService;
import com.chr.project.square.fms.service.FmsToMesInterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping(FmsUrlConstant.FMS_URL_FMS_TO_MES_INTER_ROOT)
public class FmsToMesInterController extends BaseController<FmsToMesInterService, FmsToMesInter> {
    @Autowired
    private FmsToMesInterService fmsToMesInterService;
    
    @Override
    protected FmsToMesInterService service() {
        return fmsToMesInterService;
    }

    @PostMapping("reloadPostCount")
    public ResponseEntity reloadPostCount(@RequestBody Request<FmsToMesInter> data) {
        return ResponseEntity.success(fmsToMesInterService.reloadPostCount(data.getData()));
    }
}
