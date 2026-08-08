package com.chr.project.square.fms.mapper;

import com.chr.base.BaseMapper;
import com.chr.common.result.Page;
import com.chr.project.square.fms.dto.DeviceRealTimeStateDto;

import com.chr.project.square.fms.entity.DevicePerformance;
import com.chr.project.square.fms.entity.DeviceRealTimeState;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface DeviceRealTimeStateMapper extends BaseMapper<DeviceRealTimeState> {
    List<DeviceRealTimeState> getDeviceRealTimeState(Page<DeviceRealTimeStateDto> data);
    int getDeviceRealTimeStateTotal(Page<DeviceRealTimeStateDto> data);
    DeviceRealTimeState selectByDeviceNo(String deviceNo);

    /**
     * 时间倒序排，最近的时间开始
     * @param hour yyyy-MM-dd HH
     * @param deviceNo
     * @return
     */
    List<DeviceRealTimeState> selectDrsDescByDay(@Param("hour") String hour,@Param("deviceNo") String deviceNo,@Param("list") List<Integer> list);
    /**
     * 正序排 最远的时间开始
     * @param hour yyyy-MM-dd HH
     * @param deviceNo
     * @return
     */
    List<DeviceRealTimeState> selectDrsAscByDay(@Param("hour") String hour,@Param("deviceNo") String deviceNo,@Param("list") List<Integer> list);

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