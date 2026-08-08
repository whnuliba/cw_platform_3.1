package com.chr.project.square.fms.service;

import com.chr.base.BaseService;
import com.chr.common.result.Page;
import com.chr.project.square.fms.dto.DevicePerformanceDto;
import com.chr.project.square.fms.dto.DeviceRealTimeStateDto;
import com.chr.project.square.fms.entity.BusinessApproval;
import com.chr.project.square.fms.entity.DevicePerformance;
import com.chr.project.square.fms.entity.DeviceRealTimeState;

import java.util.List;

public interface DevicePerformanceService extends BaseService<DevicePerformance> {

    Page<DevicePerformance> getDevicePerformance(Page<DevicePerformanceDto> page);
    DevicePerformance selectByDeviceNo(String deviceNo);
}
