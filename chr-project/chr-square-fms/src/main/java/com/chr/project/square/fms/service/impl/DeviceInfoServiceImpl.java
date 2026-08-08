package com.chr.project.square.fms.service.impl;

import com.chr.base.BaseServiceImpl;
import com.chr.common.result.Page;
import com.chr.project.square.fms.dto.DeviceAlarmDto;
import com.chr.project.square.fms.entity.DeviceAlarm;
import com.chr.project.square.fms.entity.DeviceInfo;
import com.chr.project.square.fms.mapper.DeviceInfoMapper;
import com.chr.project.square.fms.service.DeviceInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author wanghao
 * @date 2021/6/22 10:20
 * VERSION 1.0
 */
@Service
public class DeviceInfoServiceImpl extends BaseServiceImpl<DeviceInfoMapper, DeviceInfo> implements DeviceInfoService {
    @Autowired
    private DeviceInfoMapper deviceInfoMapper;
    @Override
    protected DeviceInfoMapper mapper() {
        return deviceInfoMapper;
    }
    @Override
    protected DeviceInfo defaultModel() {
        return new DeviceInfo();
    }

    @Override
    public Page<DeviceInfo> getDeviceInfo(Page<DeviceInfo> page) {
        if(page.getRequestData()==null)
            page.setRequestData(new DeviceInfo());
        List<DeviceInfo> lst =mapper().getDeviceInfo(page);
        int count = mapper().getDeviceInfoTotal(page);
        return Page.getPage(lst,count);
    }

    @Override
    public List<DeviceInfo> getAllDeviceInfo() {
        List<DeviceInfo> lst =mapper().getAllDeviceInfo();
        return lst;
    }

    @Override
    public  String getDeviceIDByNo(String deviceNo){
        return mapper().getDeviceIdByNo(deviceNo);
    }
}
