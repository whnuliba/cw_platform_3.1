package com.chr.project.square.fms.controller;

import com.chr.base.BaseController;
import com.chr.base.BaseLongController;
import com.chr.common.result.Page;
import com.chr.common.result.ResponseEntity;
import com.chr.project.square.fms.common.FmsUrlConstant;
import com.chr.project.square.fms.dto.LaserWeldDto;
import com.chr.project.square.fms.entity.LaserWeld;
import com.chr.project.square.fms.service.LaserWeldService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping(FmsUrlConstant.FMS_URL_LaserWeld_ROOT)
public class LaserWeldController extends BaseLongController<LaserWeldService, LaserWeld>
{
    @Autowired
    private LaserWeldService laserWeldService;
    @Override
    protected LaserWeldService service() {
        return laserWeldService;
    }

    @PostMapping(FmsUrlConstant.FMS_URL_LaserWeld_ROOT_GetLaserWeld)
    public ResponseEntity<LaserWeld> getLaserWeld(@RequestBody Page<LaserWeldDto> data){
        return ResponseEntity.success(laserWeldService.getLaserWeld(data));
    }
}