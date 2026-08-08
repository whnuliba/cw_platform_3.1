package com.chr.project.square.fms.service;

import com.chr.base.BaseService;
import com.chr.common.result.Page;
import com.chr.project.square.fms.entity.DeviceStateCode;


public interface DeviceStateCodeService extends BaseService<DeviceStateCode> {

    Page<DeviceStateCode> getDeviceStateCode(Page<DeviceStateCode> page);
}

