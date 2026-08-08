package com.chr.project.square.fms.controller;

import com.chr.base.BaseController;
import com.chr.base.BaseLongController;
import com.chr.common.result.Page;
import com.chr.common.result.ResponseEntity;
import com.chr.project.square.fms.common.FmsUrlConstant;
import com.chr.project.square.fms.dto.CoatingProcessDto;
import com.chr.project.square.fms.entity.CoatingProcess;
import com.chr.project.square.fms.service.CoatingProcessService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(FmsUrlConstant.FMS_URL_CoatingProcess_ROOT)
public class CoatingProcessController extends BaseLongController<CoatingProcessService, CoatingProcess>
{
    @Autowired
    private CoatingProcessService coatingProcessService;
    @Override
    protected CoatingProcessService service() {
        return coatingProcessService;
    }

    @PostMapping(FmsUrlConstant.FMS_URL_CoatingProcess_ROOT_GetCoatingProcess)
    public ResponseEntity<CoatingProcess> getCoatingProcess(@RequestBody Page<CoatingProcessDto> data){
        return ResponseEntity.success(coatingProcessService.getCoatingProcess(data));
    }
}
