package com.chr.project.square.fms.mapper;

import com.chr.base.BaseMapper;
import com.chr.project.square.fms.entity.DeviceStopDateTime;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

@Mapper
@Repository
public interface DeviceStopDateTimeMapper extends BaseMapper<DeviceStopDateTime> {
    int selectByStatisticalHour(String statisticalHour,String deviceId);

    /**
     * 定时清除数据 By Time
     *
     * @Author XGP
     * @Date 2021/12/17 09:28
     * @param time
     * @return int
     **/
    int deleteByCreateTime(String time);
}