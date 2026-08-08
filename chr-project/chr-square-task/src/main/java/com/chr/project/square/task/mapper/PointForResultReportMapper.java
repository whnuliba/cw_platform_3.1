package com.chr.project.square.task.mapper;

import com.chr.project.square.task.entity.ChargeResultReport;
import com.chr.project.square.task.entity.PointForResultReport;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface PointForResultReportMapper {
    int deleteByPrimaryKey(String id);

    int insert(PointForResultReport record);

    int insertSelective(PointForResultReport record);

    PointForResultReport selectByPrimaryKey(String id);

    int updateByPrimaryKeySelective(PointForResultReport record);

    int updateByPrimaryKey(PointForResultReport record);
    int insertBatch(List<PointForResultReport> list);

}