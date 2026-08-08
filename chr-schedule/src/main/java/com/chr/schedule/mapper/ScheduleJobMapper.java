package com.chr.schedule.mapper;

import com.chr.base.BaseMapper;
import com.chr.schedule.entity.ScheduleJob;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

@Mapper
@Repository
public interface ScheduleJobMapper extends BaseMapper<ScheduleJob> {
    ScheduleJob selectByGrpAndCode(@Param("scheduleCode") String scheduleCode,@Param("scheduleGrpCode") String scheduleGrpCode);
}