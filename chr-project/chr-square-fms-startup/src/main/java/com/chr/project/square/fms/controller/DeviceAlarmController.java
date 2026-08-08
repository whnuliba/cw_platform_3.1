package com.chr.project.square.fms.controller;

import com.chr.base.BaseController;
import com.chr.common.result.Page;
import com.chr.common.result.ResponseEntity;
import com.chr.project.square.fms.common.FmsUrlConstant;
import com.chr.project.square.fms.dto.DeviceAlarmDto;
import com.chr.project.square.fms.entity.DeviceAlarm;
import com.chr.project.square.fms.service.DeviceAlarmService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;



@RestController
@RequestMapping(FmsUrlConstant.FMS_URL_DeviceAlarm_ROOT)
public class DeviceAlarmController extends BaseController<DeviceAlarmService, DeviceAlarm> {

    @Autowired
    private  DeviceAlarmService deviceAlarmService;
    @Override
    protected DeviceAlarmService service() {
        return deviceAlarmService;
    }

    @PostMapping(FmsUrlConstant.FMS_URL_DeviceAlarm_ROOT_GetDeviceAlarm)
    public ResponseEntity<DeviceAlarm> getDeviceAlarm(@RequestBody Page<DeviceAlarmDto> data){
        return ResponseEntity.success(deviceAlarmService.getDeviceAlarm(data));
    }
}
