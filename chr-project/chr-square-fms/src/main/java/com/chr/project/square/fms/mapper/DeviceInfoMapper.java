package com.chr.project.square.fms.mapper;

import com.chr.base.BaseMapper;
import com.chr.common.result.Page;
import com.chr.project.square.fms.entity.DeviceInfo;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface DeviceInfoMapper extends BaseMapper<DeviceInfo> {
    List<DeviceInfo> getDeviceInfo(Page<DeviceInfo> data);
    int getDeviceInfoTotal(Page<DeviceInfo> data);
    List<DeviceInfo> getAllDeviceInfo();
    String getDeviceIdByNo(String deviceNo);
}