package com.chr.project.square.fms.service.impl;

import com.chr.base.BaseServiceImpl;
import com.chr.common.result.Page;
import com.chr.project.square.fms.entity.DeviceStateCode;
import com.chr.project.square.fms.mapper.DeviceStateCodeMapper;
import com.chr.project.square.fms.service.DeviceStateCodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DeviceStateCodeServiceImpl extends BaseServiceImpl<DeviceStateCodeMapper, DeviceStateCode> implements DeviceStateCodeService {
    @Autowired
    private DeviceStateCodeMapper deviceStateCodeMapper;
    @Override
    protected DeviceStateCodeMapper mapper() {
        return deviceStateCodeMapper;
    }
    @Override
    protected DeviceStateCode defaultModel() {
        return new DeviceStateCode();
    }

    @Override
    public Page<DeviceStateCode> getDeviceStateCode(Page<DeviceStateCode> page) {
        if(page.getRequestData()==null)
            page.setRequestData(new DeviceStateCode());
        List<DeviceStateCode> lst =mapper().getDeviceStateCode(page);
        int count = mapper().getDeviceStateCodeTotal(page);
        return Page.getPage(lst,count);
    }
}