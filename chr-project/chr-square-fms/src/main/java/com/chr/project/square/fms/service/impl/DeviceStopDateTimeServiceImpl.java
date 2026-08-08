package com.chr.project.square.fms.service.impl;

import com.chr.base.BaseServiceImpl;
import com.chr.project.square.fms.entity.DeviceStopDateTime;
import com.chr.project.square.fms.mapper.DeviceStopDateTimeMapper;
import com.chr.project.square.fms.service.DeviceStopDateTimeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class DeviceStopDateTimeServiceImpl extends BaseServiceImpl<DeviceStopDateTimeMapper, DeviceStopDateTime>
        implements DeviceStopDateTimeService {
    @Autowired
    private DeviceStopDateTimeMapper deviceStopDateTimeMapper;
    @Override
    protected DeviceStopDateTimeMapper mapper() {
        return deviceStopDateTimeMapper;
    }

    @Override
    protected DeviceStopDateTime defaultModel() {
        return new DeviceStopDateTime();
    }

    @Override
    public int selectByStatisticalHour(String statisticalHour,String deviceId) {
        return deviceStopDateTimeMapper.selectByStatisticalHour(statisticalHour, deviceId);
    }

    @Override
    public int deleteByCreateTime(String time) {
        return deviceStopDateTimeMapper.deleteByCreateTime(time);
    }
}
