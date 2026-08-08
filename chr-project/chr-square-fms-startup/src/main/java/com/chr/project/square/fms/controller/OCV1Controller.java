package com.chr.project.square.fms.controller;

import com.chr.base.BaseController;
import com.chr.base.BaseLongController;
import com.chr.common.result.Page;
import com.chr.common.result.ResponseEntity;
import com.chr.project.square.fms.common.FmsUrlConstant;
import com.chr.project.square.fms.dto.OCV1Dto;
import com.chr.project.square.fms.entity.OCV1;
import com.chr.project.square.fms.service.OCV1Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(FmsUrlConstant.FMS_URL_OCV1_ROOT)
public class OCV1Controller extends BaseLongController<OCV1Service, OCV1>
{
    @Autowired
    private OCV1Service ocv1Service;
    @Override
    protected OCV1Service service() {
        return ocv1Service;
    }

    @PostMapping(FmsUrlConstant.FMS_URL_OCV1_ROOT_GETOCV1)
    public ResponseEntity<OCV1> getOCV1(@RequestBody Page<OCV1Dto> data){
        return ResponseEntity.success(ocv1Service.getOCV1(data));
    }
}