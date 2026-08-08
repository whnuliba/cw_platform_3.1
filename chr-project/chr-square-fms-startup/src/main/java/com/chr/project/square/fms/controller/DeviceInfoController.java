package com.chr.project.square.fms.controller;

import com.chr.base.BaseController;
import com.chr.common.result.Page;
import com.chr.common.result.ResponseEntity;
import com.chr.project.square.fms.common.FmsUrlConstant;
import com.chr.project.square.fms.entity.DeviceInfo;
import com.chr.project.square.fms.service.DeviceInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


@RestController
@RequestMapping(FmsUrlConstant.FMS_URL_DeviceInfo_ROOT)
public class DeviceInfoController extends BaseController<DeviceInfoService, DeviceInfo> {

    @Autowired
    private  DeviceInfoService deviceInfoService;
    @Override
    protected DeviceInfoService service() {
        return deviceInfoService;
    }

    @PostMapping(FmsUrlConstant.FMS_URL_DeviceInfo_ROOT_GetDeviceInfo)
    public ResponseEntity<DeviceInfo> getDeviceInfo(@RequestBody Page<DeviceInfo> data){
        return ResponseEntity.success(deviceInfoService.getDeviceInfo(data));
    }

    @PostMapping(FmsUrlConstant.FMS_URL_DeviceInfo_ROOT_GetAllDeviceInfo)
    public ResponseEntity<List<DeviceInfo>> getAllDeviceInfo(){
        return ResponseEntity.success(deviceInfoService.getAllDeviceInfo());
    }
}