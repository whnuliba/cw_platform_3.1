package com.chr.project.square.fms.controller;

import com.chr.base.BaseController;
import com.chr.base.BaseLongController;
import com.chr.common.result.Page;
import com.chr.common.result.ResponseEntity;
import com.chr.project.square.fms.common.FmsUrlConstant;
import com.chr.project.square.fms.dto.OCV3Dto;
import com.chr.project.square.fms.entity.OCV3;
import com.chr.project.square.fms.service.OCV3Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping(FmsUrlConstant.FMS_URL_OCV3_ROOT)
public class OCV3Controller extends BaseLongController<OCV3Service, OCV3>
{
    @Autowired
    private OCV3Service ocv3Service;
    @Override
    protected OCV3Service service() {
        return ocv3Service;
    }

    @PostMapping(FmsUrlConstant.FMS_URL_OCV3_ROOT_GETOCV3)
    public ResponseEntity<OCV3> getOCV3(@RequestBody Page<OCV3Dto> data){
        return ResponseEntity.success(ocv3Service.getOCV3(data));
    }
}