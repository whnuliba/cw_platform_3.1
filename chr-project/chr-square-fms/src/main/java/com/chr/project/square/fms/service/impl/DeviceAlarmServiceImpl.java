package com.chr.project.square.fms.service.impl;

import com.chr.base.BaseServiceImpl;
import com.chr.common.result.Page;
import com.chr.project.square.fms.dto.DeviceAlarmDto;
import com.chr.project.square.fms.entity.DeviceAlarm;
import com.chr.project.square.fms.mapper.DeviceAlarmMapper;
import com.chr.project.square.fms.service.DeviceAlarmService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DeviceAlarmServiceImpl extends BaseServiceImpl<DeviceAlarmMapper, DeviceAlarm> implements DeviceAlarmService {
    @Autowired
    private DeviceAlarmMapper deviceInfoMapper;
    @Override
    protected DeviceAlarmMapper mapper() {
        return deviceInfoMapper;
    }
    @Override
    protected DeviceAlarm defaultModel() {
        return new DeviceAlarm();
    }

    @Override
    public Page<DeviceAlarm> getDeviceAlarm(Page<DeviceAlarmDto> page) {
        if(page.getRequestData()==null)
            page.setRequestData(new DeviceAlarmDto());
        List<DeviceAlarm> lst =mapper().getDeviceAlarm(page);
        int count = mapper().getDeviceAlarmTotal(page);
        return Page.getPage(lst,count);
    }

    @Override
    public int save(DeviceAlarm deviceAlarm) {
        return deviceInfoMapper.insert(deviceAlarm);
    }
}
