package com.chr.project.square.fms.controller;

import com.chr.base.BaseController;
import com.chr.common.result.Page;
import com.chr.common.result.ResponseEntity;
import com.chr.project.square.fms.common.FmsUrlConstant;
import com.chr.project.square.fms.dto.DeviceRealTimeStateDto;
import com.chr.project.square.fms.entity.DeviceRealTimeState;
import com.chr.project.square.fms.service.DeviceRealTimeStateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(FmsUrlConstant.FMS_URL_DeviceRealTimeState_ROOT)
public class DeviceRealTimeStateController extends BaseController<DeviceRealTimeStateService, DeviceRealTimeState> {

    @Autowired
    private  DeviceRealTimeStateService deviceRealTimeStateService;
    @Override
    protected DeviceRealTimeStateService service() {
        return deviceRealTimeStateService;
    }

    @PostMapping(FmsUrlConstant.FMS_URL_DeviceRealTimeState_ROOT_GetDeviceRealTimeState)
    public ResponseEntity<DeviceRealTimeState> getDeviceRealTimeState(@RequestBody Page<DeviceRealTimeStateDto> data){
        return ResponseEntity.success(deviceRealTimeStateService.getDeviceRealTimeState(data));
    }
}