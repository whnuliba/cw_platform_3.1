package com.chr.project.square.fms.service;

import com.chr.common.result.Page;
import com.chr.project.square.fms.dto.DCIRDto;
import com.chr.project.square.fms.dto.DailyEfficiencyStatisticsDto;
import com.chr.project.square.fms.entity.DCIR;
import com.chr.project.square.fms.entity.DailyEfficiencyStatistics;

import java.util.Date;
import java.util.List;

public interface DailyEfficiencyStatisticsService {
    DailyEfficiencyStatistics selectByDayAndLineAndProcess(String day, Long lineNo, String processCode,String deviceNo,int cellState,Integer retest, Date date);
    int insert(DailyEfficiencyStatistics record);
    int IncreaseByDayAndLineAndProcess(int increase, String day, Long lineNo, String processCode, String deviceNo, int cellState, Integer retest, Date date);
    List<DailyEfficiencyStatistics> selectByDay(String day);
    Page<DailyEfficiencyStatistics> selectByTime(Page<DailyEfficiencyStatisticsDto> page);
    int onlineNumByDayAndLineAndProcess(DailyEfficiencyStatistics dailyEfficiencyStatistics);
    /**
     * 定时清除数据 By Time
     *
     * @Author XGP
     * @Date 2021/12/17 09:28
     * @param time
     * @return int
     **/
    int deleteByStatisticsTime(String time);
}
