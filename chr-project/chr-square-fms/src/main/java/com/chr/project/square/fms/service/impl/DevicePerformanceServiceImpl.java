package com.chr.project.square.fms.service.impl;

import com.chr.base.BaseServiceImpl;
import com.chr.common.result.Page;
import com.chr.project.square.fms.dto.DevicePerformanceDto;
import com.chr.project.square.fms.dto.DeviceRealTimeStateDto;
import com.chr.project.square.fms.entity.DeviceInfo;
import com.chr.project.square.fms.entity.DevicePerformance;
import com.chr.project.square.fms.entity.DeviceRealTimeState;
import com.chr.project.square.fms.mapper.DeviceInfoMapper;
import com.chr.project.square.fms.mapper.DevicePerformanceMapper;
import com.chr.project.square.fms.service.DevicePerformanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DevicePerformanceServiceImpl extends BaseServiceImpl<DevicePerformanceMapper, DevicePerformance> implements DevicePerformanceService {
    @Autowired
    private DevicePerformanceMapper devicePerformanceMapper;
    @Override
    protected DevicePerformanceMapper mapper() {
        return devicePerformanceMapper;
    }
    @Override
    protected DevicePerformance defaultModel() {
        return new DevicePerformance();
    }


    @Override
    public Page<DevicePerformance> getDevicePerformance(Page<DevicePerformanceDto> page) {
        if(page.getRequestData()==null)
            page.setRequestData(new DevicePerformanceDto());
        List<DevicePerformance> lst =mapper().getDevicePerformance(page);
        int count = mapper().getDevicePerformanceTotal(page);
        return Page.getPage(lst,count);
    }
    @Override
    public DevicePerformance selectByDeviceNo(String deviceNo) {
        return  devicePerformanceMapper.selectByDeviceNo(deviceNo);
    }
}