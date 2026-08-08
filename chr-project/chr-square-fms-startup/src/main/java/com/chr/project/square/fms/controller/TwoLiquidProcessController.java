package com.chr.project.square.fms.controller;

import com.chr.base.BaseController;
import com.chr.base.BaseLongController;
import com.chr.common.result.Page;
import com.chr.common.result.ResponseEntity;
import com.chr.project.square.fms.common.FmsUrlConstant;
import com.chr.project.square.fms.dto.TwoLiquidProcessDto;
import com.chr.project.square.fms.entity.TwoLiquidProcess;
import com.chr.project.square.fms.service.TwoLiquidProcessService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(FmsUrlConstant.FMS_URL_TWOLIQUIDPROCESS_ROOT)
public class TwoLiquidProcessController extends BaseLongController<TwoLiquidProcessService, TwoLiquidProcess>
{
    @Autowired
    private TwoLiquidProcessService twoLiquidProcessService;
    @Override
    protected TwoLiquidProcessService service() {
        return twoLiquidProcessService;
    }

    @PostMapping(FmsUrlConstant.FMS_URL_TWOLIQUIDPROCESS_ROOT_GET_TWOLIQUIDPROCESS)
    public ResponseEntity<TwoLiquidProcess> getTwoLiquidProcess(@RequestBody Page<TwoLiquidProcessDto> data){
        return ResponseEntity.success(twoLiquidProcessService.getTwoLiquidProcess(data));
    }
}