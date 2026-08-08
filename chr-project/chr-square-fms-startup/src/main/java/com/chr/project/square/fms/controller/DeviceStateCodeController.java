package com.chr.project.square.fms.controller;

import com.chr.base.BaseController;
import com.chr.common.result.Page;
import com.chr.common.result.ResponseEntity;
import com.chr.project.square.fms.common.FmsUrlConstant;
import com.chr.project.square.fms.entity.DeviceStateCode;
import com.chr.project.square.fms.service.DeviceStateCodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping(FmsUrlConstant.FMS_URL_DeviceStateCode_ROOT)
public class DeviceStateCodeController extends BaseController<DeviceStateCodeService, DeviceStateCode> {

    @Autowired
    private  DeviceStateCodeService deviceStateCodeService;
    @Override
    protected DeviceStateCodeService service() {
        return deviceStateCodeService;
    }

    @PostMapping(FmsUrlConstant.FMS_URL_DeviceStateCode_ROOT_GetDeviceStateCode)
    public ResponseEntity<DeviceStateCode> getDeviceStateCode(@RequestBody Page<DeviceStateCode> data){
        return ResponseEntity.success(deviceStateCodeService.getDeviceStateCode(data));
    }
}