package com.chr.project.square.fms.service.impl;

import com.chr.common.Constant;
import com.chr.common.result.Page;
import com.chr.project.square.fms.dto.DCIRDto;
import com.chr.project.square.fms.dto.DailyEfficiencyStatisticsDto;
import com.chr.project.square.fms.entity.DCIR;
import com.chr.project.square.fms.entity.DailyEfficiencyStatistics;
import com.chr.project.square.fms.mapper.DailyEfficiencyStatisticsMapper;
import com.chr.project.square.fms.service.DailyEfficiencyStatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

@Service
public class DailyEfficiencyStatisticsServiceImpl  implements DailyEfficiencyStatisticsService {
    @Autowired
    private DailyEfficiencyStatisticsMapper dailyEfficiencyStatisticsMapper;
    @Override
    public DailyEfficiencyStatistics selectByDayAndLineAndProcess(String day, Long lineNo, String processCode,String deviceNo,int cellState,Integer retest, Date date) {
        Calendar calendar = Calendar.getInstance();
        if(null !=date)
            calendar.setTime(date);
        int hour = calendar.get(Calendar.HOUR_OF_DAY); // 24小时制
        if(retest==null) retest= Constant.ReTestState.NORMAL.getValue();
        return dailyEfficiencyStatisticsMapper.selectByDayAndLineAndProcess(day,lineNo,processCode,deviceNo,cellState,hour,retest);
    }

    @Override
    public int insert(DailyEfficiencyStatistics record) {

        Calendar calendar = Calendar.getInstance();
        if(null !=record.getMyDateTime())
            calendar.setTime(record.getMyDateTime());
        int hour = calendar.get(Calendar.HOUR_OF_DAY); // 24小时制
        record.setStatus(hour);
        calendar.set(Calendar.MINUTE,0);
        calendar.set(Calendar.SECOND,0);
        calendar.set(Calendar.MILLISECOND,0);
        record.setStatisticsTime(calendar.getTime());
        if(record.getRetest()==null) record.setRetest( Constant.ReTestState.NORMAL.getValue());
        return dailyEfficiencyStatisticsMapper.insert(record);
    }
    @Override
    public int IncreaseByDayAndLineAndProcess(int increase, String day, Long lineNo, String processCode, String deviceNo, int cellState, Integer retest, Date date) {
        Calendar calendar = Calendar.getInstance();
        if(null !=date)
            calendar.setTime(date);
        int hour = calendar.get(Calendar.HOUR_OF_DAY); // 24小时制
        if(retest==null) retest= Constant.ReTestState.NORMAL.getValue();
        return dailyEfficiencyStatisticsMapper.IncreaseByDayAndLineAndProcess(increase,day,lineNo,processCode,deviceNo,cellState,hour, retest);
    }

    @Override
    public List<DailyEfficiencyStatistics> selectByDay(String day) {
        return dailyEfficiencyStatisticsMapper.selectByDay(day);
    }

    @Override
    public Page<DailyEfficiencyStatistics> selectByTime(Page<DailyEfficiencyStatisticsDto> page) {
        if(page.getRequestData()==null)
            page.setRequestData(new DailyEfficiencyStatisticsDto());
        List<DailyEfficiencyStatistics> lst =dailyEfficiencyStatisticsMapper.selectByTime(page);
        int count = dailyEfficiencyStatisticsMapper.getDailyEfficiencyStatisticsTotal(page);
        return Page.getPage(lst,count);
    }

    @Override
    public int onlineNumByDayAndLineAndProcess(DailyEfficiencyStatistics dailyEfficiencyStatistics) {
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY); // 24小时制
        dailyEfficiencyStatistics.setStatus(hour);
        if(dailyEfficiencyStatistics.getRetest()==null) dailyEfficiencyStatistics.setRetest(Constant.ReTestState.NORMAL.getValue());
        return dailyEfficiencyStatisticsMapper.onlineNumByDayAndLineAndProcess(dailyEfficiencyStatistics);
    }

    @Override
    public int deleteByStatisticsTime(String time) {
        return dailyEfficiencyStatisticsMapper.deleteByStatisticsTime(time);
    }


}
