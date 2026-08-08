package com.chr.project.square.fms.service;

import com.chr.base.BaseService;
import com.chr.common.result.Page;
import com.chr.project.square.fms.dto.DeviceAlarmDto;
import com.chr.project.square.fms.entity.DeviceAlarm;
import com.chr.project.square.fms.entity.DeviceInfo;

import java.util.List;

/**
 * @author wanghao
 * @date 2021/6/22 10:19
 * VERSION 1.0
 */
public interface DeviceInfoService extends BaseService<DeviceInfo> {

    Page<DeviceInfo> getDeviceInfo(Page<DeviceInfo> page);

    List<DeviceInfo> getAllDeviceInfo();

    String getDeviceIDByNo(String deviceNo);
}
