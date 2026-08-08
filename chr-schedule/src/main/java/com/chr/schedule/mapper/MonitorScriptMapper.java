package com.chr.schedule.mapper;

import com.chr.base.BaseMapper;
import com.chr.schedule.entity.MonitorScript;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

@Mapper
@Repository
public interface MonitorScriptMapper  extends BaseMapper< MonitorScript> {
    String selectScriptById(String id);
    int updateByPrimaryKeyWithBLOBs(MonitorScript record);
}
