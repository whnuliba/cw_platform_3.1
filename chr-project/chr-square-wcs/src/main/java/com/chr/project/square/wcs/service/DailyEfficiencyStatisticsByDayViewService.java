package com.chr.project.square.wcs.service;

import com.chr.base.BaseService;
import com.chr.project.square.wcs.dto.HomeDto;
import com.chr.project.square.wcs.entity.DailyEfficiencyStatisticsByDayView;

import java.util.List;

public interface DailyEfficiencyStatisticsByDayViewService extends BaseService<DailyEfficiencyStatisticsByDayView> {
    HomeDto getHomeAllData();
    //added by muwm 2021-11-29 --begin 增加获取设备当天统计数据
    List<DailyEfficiencyStatisticsByDayView> getDevcieDataByToday();
    //added by muwm 2021-11-29 --end
}
