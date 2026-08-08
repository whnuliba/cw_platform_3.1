package com.chr.project.square.fms.mapper;

import com.chr.base.BaseMapper;
import com.chr.common.result.Page;
import com.chr.project.square.fms.entity.DeviceInfo;
import com.chr.project.square.fms.entity.DeviceStateCode;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface DeviceStateCodeMapper extends BaseMapper<DeviceStateCode> {
    List<DeviceStateCode> getDeviceStateCode(Page<DeviceStateCode> data);
    int getDeviceStateCodeTotal(Page<DeviceStateCode> data);
}