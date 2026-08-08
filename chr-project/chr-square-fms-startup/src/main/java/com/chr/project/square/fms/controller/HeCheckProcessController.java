package com.chr.project.square.fms.controller;

import com.chr.base.BaseController;
import com.chr.base.BaseLongController;
import com.chr.common.result.Page;
import com.chr.common.result.ResponseEntity;
import com.chr.project.square.fms.common.FmsUrlConstant;
import com.chr.project.square.fms.dto.HeCheckProcessDto;
import com.chr.project.square.fms.entity.HeCheckProcess;
import com.chr.project.square.fms.service.HeCheckProcessService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping(FmsUrlConstant.FMS_URL_HECHECKPROCESS_ROOT)
public class HeCheckProcessController extends BaseLongController<HeCheckProcessService, HeCheckProcess>
{
    @Autowired
    private HeCheckProcessService heCheckProcessService;
    @Override
    protected HeCheckProcessService service() {
        return heCheckProcessService;
    }

    @PostMapping(FmsUrlConstant.FMS_URL_HECHECKPROCESS_ROOT_GET_HECHECKPROCESS)
    public ResponseEntity<HeCheckProcess> getHeCheckProcess(@RequestBody Page<HeCheckProcessDto> data){
        return ResponseEntity.success(heCheckProcessService.getHeCheckProcess(data));
    }
}