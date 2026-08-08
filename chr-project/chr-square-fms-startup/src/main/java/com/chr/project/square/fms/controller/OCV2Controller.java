package com.chr.project.square.fms.controller;

import com.chr.base.BaseController;
import com.chr.base.BaseLongController;
import com.chr.common.result.Page;
import com.chr.common.result.ResponseEntity;
import com.chr.project.square.fms.common.FmsUrlConstant;
import com.chr.project.square.fms.dto.OCV2Dto;
import com.chr.project.square.fms.entity.OCV2;
import com.chr.project.square.fms.service.OCV2Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(FmsUrlConstant.FMS_URL_OCV2_ROOT)
public class OCV2Controller extends BaseLongController<OCV2Service, OCV2>
{
    @Autowired
    private OCV2Service ocv2Service;
    @Override
    protected OCV2Service service() {
        return ocv2Service;
    }

    @PostMapping(FmsUrlConstant.FMS_URL_OCV2_ROOT_GETOCV2)
    public ResponseEntity<OCV2> getOCV2(@RequestBody Page<OCV2Dto> data){
        return ResponseEntity.success(ocv2Service.getOCV2(data));
    }
}