package com.chr.project.square.fms.controller;

import com.chr.base.BaseController;
import com.chr.base.BaseLongController;
import com.chr.common.result.Page;
import com.chr.common.result.ResponseEntity;
import com.chr.project.square.fms.common.FmsUrlConstant;
import com.chr.project.square.fms.dto.ChargeResultDto;
import com.chr.project.square.fms.entity.ChargeResult;
import com.chr.project.square.fms.service.ChargeResultService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping(FmsUrlConstant.FMS_URL_CHARGERESULT_ROOT)
public class ChargeResultController extends BaseLongController<ChargeResultService, ChargeResult>
{
    @Autowired
    private ChargeResultService chargeResultService;
    @Override
    protected ChargeResultService service() {
        return chargeResultService;
    }

    @PostMapping(FmsUrlConstant.FMS_URL_CHARGERESULT_ROOT_GETCHARGERESULT)
    public ResponseEntity<ChargeResult> getChargeResult(@RequestBody Page<ChargeResultDto> data){
        return ResponseEntity.success(chargeResultService.getChargeResult(data));
    }
}