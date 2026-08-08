package com.chr.project.square.fms.controller;

import com.chr.base.BaseController;
import com.chr.base.BaseLongController;
import com.chr.common.result.Page;
import com.chr.common.result.ResponseEntity;
import com.chr.project.square.fms.common.FmsUrlConstant;
import com.chr.project.square.fms.dto.DCIRDto;
import com.chr.project.square.fms.entity.DCIR;
import com.chr.project.square.fms.service.DCIRService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping(FmsUrlConstant.FMS_URL_DCIR_ROOT)
public class DCIRController extends BaseLongController<DCIRService, DCIR>
{
    @Autowired
    private DCIRService dcirService;
    @Override
    protected DCIRService service() {
        return dcirService;
    }

    @PostMapping(FmsUrlConstant.FMS_URL_DCIR_ROOT_GETDCIR)
    public ResponseEntity<DCIR> getDCIR(@RequestBody Page<DCIRDto> data){
        return ResponseEntity.success(dcirService.getDCIR(data));
    }
}