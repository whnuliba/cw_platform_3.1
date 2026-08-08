package com.chr.project.square.fms.service;

import com.chr.base.BaseService;
import com.chr.project.square.fms.entity.DeviceStopDateTime;

public interface DeviceStopDateTimeService  extends BaseService<DeviceStopDateTime> {
    int selectByStatisticalHour(String statisticalDay,String deviceId);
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
