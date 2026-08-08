package com.chr.project.square.fms.service.impl;

import com.chr.base.BaseServiceImpl;
import com.chr.common.result.Page;
import com.chr.project.square.fms.dto.DeviceRealTimeStateDto;
import com.chr.project.square.fms.entity.DeviceRealTimeState;
import com.chr.project.square.fms.mapper.DeviceRealTimeStateMapper;
import com.chr.project.square.fms.service.DeviceRealTimeStateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
public class DeviceRealTimeStateServiceImpl extends BaseServiceImpl<DeviceRealTimeStateMapper, DeviceRealTimeState> implements DeviceRealTimeStateService {
    @Autowired
    private DeviceRealTimeStateMapper deviceRealTimeStateMapper;
    @Override
    protected DeviceRealTimeStateMapper mapper() {
        return deviceRealTimeStateMapper;
    }
    @Override
    protected DeviceRealTimeState defaultModel() {
        return new DeviceRealTimeState();
    }

    @Override
    public Page<DeviceRealTimeState> getDeviceRealTimeState(Page<DeviceRealTimeStateDto> page) {
        if(page.getRequestData()==null)
            page.setRequestData(new DeviceRealTimeStateDto());
        List<DeviceRealTimeState> lst =mapper().getDeviceRealTimeState(page);
        int count = mapper().getDeviceRealTimeStateTotal(page);
        return Page.getPage(lst,count);
    }

    @Override
    public DeviceRealTimeState selectByDeviceNo(String deviceNo) {
        return deviceRealTimeStateMapper.selectByDeviceNo(deviceNo);
    }

    @Override
    public List<DeviceRealTimeState> selectDrsDescByDay(String hour, String deviceNo,Integer...deviceState) {
        return deviceRealTimeStateMapper.selectDrsDescByDay(hour,deviceNo, Arrays.asList(deviceState));
    }

    @Override
    public List<DeviceRealTimeState> selectDrsAscByDay(String hour, String deviceNo,Integer...deviceState) {
        return deviceRealTimeStateMapper.selectDrsAscByDay(hour,deviceNo,Arrays.asList(deviceState));
    }

    @Override
    public int deleteByCreateTime(String time) {
        return deviceRealTimeStateMapper.deleteByCreateTime(time);
    }

    @Override
    public int save(DeviceRealTimeState deviceRealTimeState) {
        return  deviceRealTimeStateMapper.insert(deviceRealTimeState);
    }
}
