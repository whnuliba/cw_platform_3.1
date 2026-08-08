package com.chr.project.square.fms.service;

import com.chr.base.BaseService;
import com.chr.common.result.Page;
import com.chr.project.square.fms.dto.DeviceAlarmDto;
import com.chr.project.square.fms.entity.DeviceAlarm;

public interface DeviceAlarmService extends BaseService<DeviceAlarm> {
     Page<DeviceAlarm> getDeviceAlarm(Page<DeviceAlarmDto> page);
}
