package com.chr.project.square.fms.service;

import com.chr.base.BaseService;
import com.chr.common.result.Page;
import com.chr.project.square.fms.dto.DeviceRealTimeStateDto;
import com.chr.project.square.fms.entity.DevicePerformance;
import com.chr.project.square.fms.entity.DeviceRealTimeState;

import java.util.List;

public interface DeviceRealTimeStateService extends BaseService<DeviceRealTimeState> {

     Page<DeviceRealTimeState> getDeviceRealTimeState(Page<DeviceRealTimeStateDto> page);
     DeviceRealTimeState selectByDeviceNo(String deviceNo);
     /**
      * 时间倒序排，最近的时间开始
      * @param hour yyyy-MM-dd HH
      * @param deviceNo
      * @return
      */
     List<DeviceRealTimeState> selectDrsDescByDay(String hour, String deviceNo,Integer...deviceState);
     /**
      * 正序排 最远的时间开始
      * @param hour yyyy-MM-dd HH
      * @param deviceNo
      * @return
      */
     List<DeviceRealTimeState> selectDrsAscByDay(String hour,String deviceNo,Integer...deviceState);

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
