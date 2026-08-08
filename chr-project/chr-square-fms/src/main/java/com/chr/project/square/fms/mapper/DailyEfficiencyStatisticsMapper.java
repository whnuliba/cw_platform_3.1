package com.chr.project.square.fms.mapper;

import com.chr.common.result.Page;
import com.chr.project.square.fms.dto.DCIRDto;
import com.chr.project.square.fms.dto.DailyEfficiencyStatisticsDto;
import com.chr.project.square.fms.entity.DailyEfficiencyStatistics;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

@Mapper
@Repository
public interface DailyEfficiencyStatisticsMapper {
    int deleteByPrimaryKey(Long id);

    int insert(DailyEfficiencyStatistics record);

    int insertSelective(DailyEfficiencyStatistics record);

    DailyEfficiencyStatistics selectByPrimaryKey(Long id);

    List<DailyEfficiencyStatistics> selectByTime(Page<DailyEfficiencyStatisticsDto> data);

    int getDailyEfficiencyStatisticsTotal(Page<DailyEfficiencyStatisticsDto> data);


    List<DailyEfficiencyStatistics> selectByDay(String day);

    int updateByPrimaryKeySelective(DailyEfficiencyStatistics record);

    int updateByPrimaryKey(DailyEfficiencyStatistics record);

    DailyEfficiencyStatistics selectByDayAndLineAndProcess(String day,Long lineNo,String processCode,String deviceNo,int cellState,Integer status,Integer retest);

    int IncreaseByDayAndLineAndProcess(int increase,String day,Long lineNo,String processCode,String deviceNo,int cellState,Integer status,Integer retest);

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