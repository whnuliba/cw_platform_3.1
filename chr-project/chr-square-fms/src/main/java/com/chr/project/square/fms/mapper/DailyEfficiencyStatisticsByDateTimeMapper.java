package com.chr.project.square.fms.mapper;

import com.chr.project.square.fms.entity.DailyEfficiencyStatisticsByDateTime;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface DailyEfficiencyStatisticsByDateTimeMapper {
    int insert(DailyEfficiencyStatisticsByDateTime record);

    int insertSelective(DailyEfficiencyStatisticsByDateTime record);

    List<DailyEfficiencyStatisticsByDateTime> getDailyEfficiencyStatisticsByDateTime(
            DailyEfficiencyStatisticsByDateTime record
    );

    List<DailyEfficiencyStatisticsByDateTime> getNg(DailyEfficiencyStatisticsByDateTime record);

    List<DailyEfficiencyStatisticsByDateTime> getRetestNg(DailyEfficiencyStatisticsByDateTime record);
}