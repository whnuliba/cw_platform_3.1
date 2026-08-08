package com.chr.project.square.fms.controller;

import com.chr.base.BaseController;
import com.chr.common.result.Page;
import com.chr.common.result.ResponseEntity;
import com.chr.project.square.fms.common.FmsUrlConstant;
import com.chr.project.square.fms.dto.DevicePerformanceDto;
import com.chr.project.square.fms.dto.DeviceRealTimeStateDto;
import com.chr.project.square.fms.entity.DevicePerformance;
import com.chr.project.square.fms.entity.DeviceRealTimeState;
import com.chr.project.square.fms.service.DevicePerformanceService;
import com.chr.project.square.fms.service.DeviceRealTimeStateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping(FmsUrlConstant.FMS_URL_DEVICEPERFORMANCE_ROOT)
public class DevicePerformanceController extends BaseController<DevicePerformanceService, DevicePerformance> {

    @Autowired
    private  DevicePerformanceService devicePerformanceService;
    @Override
    protected DevicePerformanceService service() {
        return devicePerformanceService;
    }

    @PostMapping(FmsUrlConstant.FMS_URL_DEVICEPERFORMANCE_ROOT_GETPERFORMANCE)
    public ResponseEntity<DevicePerformance> getDevicePerformance(@RequestBody Page<DevicePerformanceDto> data){
        return ResponseEntity.success(devicePerformanceService.getDevicePerformance(data));
    }
}