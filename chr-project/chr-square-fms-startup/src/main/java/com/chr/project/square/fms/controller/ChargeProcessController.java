package com.chr.project.square.fms.controller;

import com.chr.base.BaseController;
import com.chr.common.result.Page;
import com.chr.common.result.ResponseEntity;
import com.chr.project.square.fms.common.FmsUrlConstant;
import com.chr.project.square.fms.dto.ChargeProcessDto;
import com.chr.project.square.fms.entity.ChargeProcess;
import com.chr.project.square.fms.service.ChargeProcessService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(FmsUrlConstant.FMS_URL_ChargeProcess_ROOT)
public class ChargeProcessController extends BaseController<ChargeProcessService, ChargeProcess>
{
    @Autowired
    private ChargeProcessService chargeProcessService;
    @Override
    protected ChargeProcessService service() {
        return chargeProcessService;
    }

    @PostMapping(FmsUrlConstant.FMS_URL_ChargeProcess_ROOT_GetChargeProcess)
    public ResponseEntity<ChargeProcess> getChargeProcess(@RequestBody Page<ChargeProcessDto> data){
        return ResponseEntity.success(chargeProcessService.getChargeProcess(data));
    }
}
