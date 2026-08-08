package com.chr.project.square.fms.controller;

import com.chr.base.BaseController;
import com.chr.base.BaseLongController;
import com.chr.common.result.Page;
import com.chr.common.result.ResponseEntity;
import com.chr.project.square.fms.common.FmsUrlConstant;
import com.chr.project.square.fms.dto.OneLiquidProcessDto;
import com.chr.project.square.fms.entity.OneLiquidProcess;
import com.chr.project.square.fms.service.OneLiquidProcessService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(FmsUrlConstant.FMS_URL_ONELIQUIDPROCESS_ROOT)
public class OneLiquidProcessController extends BaseLongController<OneLiquidProcessService, OneLiquidProcess>
{
    @Autowired
    private OneLiquidProcessService oneLiquidProcessService;
    @Override
    protected OneLiquidProcessService service() {
        return oneLiquidProcessService;
    }

    @PostMapping(FmsUrlConstant.FMS_URL_ONELIQUIDPROCESS_ROOT_GET_ONELIQUIDPROCESS)
    public ResponseEntity<OneLiquidProcessDto> getOneLiquidProcess(@RequestBody Page<OneLiquidProcessDto> data){
        return ResponseEntity.success(oneLiquidProcessService.getOneLiquidProcess(data));
    }
}