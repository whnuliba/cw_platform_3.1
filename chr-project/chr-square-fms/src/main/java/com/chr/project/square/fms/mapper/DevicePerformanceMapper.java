package com.chr.project.square.fms.mapper;

import com.chr.base.BaseMapper;
import com.chr.common.result.Page;
import com.chr.project.square.fms.dto.DevicePerformanceDto;
import com.chr.project.square.fms.dto.DeviceRealTimeStateDto;
import com.chr.project.square.fms.entity.DeviceInfo;
import com.chr.project.square.fms.entity.DevicePerformance;
import com.chr.project.square.fms.entity.DeviceRealTimeState;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface DevicePerformanceMapper extends BaseMapper<DevicePerformance> {
    List<DevicePerformance> getDevicePerformance(Page<DevicePerformanceDto> data);
    int getDevicePerformanceTotal(Page<DevicePerformanceDto> data);
    DevicePerformance selectByDeviceNo(String deviceNo);
}