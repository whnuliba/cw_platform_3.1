package com.chr.project.square.fms.mapper;

import com.chr.common.result.Page;
import com.chr.project.square.fms.dto.DeviceAlarmDto;
import com.chr.project.square.fms.entity.DeviceAlarm;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import com.chr.base.BaseMapper;

import java.util.List;


@Mapper
@Repository
public interface DeviceAlarmMapper extends BaseMapper<DeviceAlarm>{

    List<DeviceAlarm> getDeviceAlarm(Page<DeviceAlarmDto> data);
    int getDeviceAlarmTotal(Page<DeviceAlarmDto> data);
}