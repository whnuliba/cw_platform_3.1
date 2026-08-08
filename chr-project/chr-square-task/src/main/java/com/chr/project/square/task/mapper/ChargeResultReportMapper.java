package com.chr.project.square.task.mapper;

import com.chr.project.square.task.entity.ChargeResultReport;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ChargeResultReportMapper {
    int deleteByPrimaryKey(String id);

    int insert(ChargeResultReport record);

    int insertSelective(ChargeResultReport record);

    ChargeResultReport selectByPrimaryKey(String id);

    int updateByPrimaryKeySelective(ChargeResultReport record);

    int updateByPrimaryKey(ChargeResultReport record);
    int insertBatch(List<ChargeResultReport> list);
}