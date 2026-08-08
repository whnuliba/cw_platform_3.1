package com.chr.project.square.fms.mapper;

import com.chr.base.BaseMapper;
import com.chr.project.square.fms.entity.HisCapReport;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface HisCapReportMapper extends BaseMapper<HisCapReport> {

    int insertList(List<HisCapReport> list);

    int selectCountByStatTime(String statTime);

}