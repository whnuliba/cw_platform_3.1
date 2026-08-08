package com.chr.project.square.wcs.mapper;

import com.chr.base.BaseMapper;
import com.chr.project.square.wcs.entity.DailyEfficiencyStatisticsByDayView;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface DailyEfficiencyStatisticsByDayViewMapper extends BaseMapper {

    List<DailyEfficiencyStatisticsByDayView> getHomeAllData(String time);

}