package com.chr.project.square.task.mapper;

import com.chr.project.square.task.entity.ChargeResultReport;
import com.chr.project.square.task.entity.SubEleResultReport;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface SubEleResultReportMapper {
    int deleteByPrimaryKey(String id);

    int insert(SubEleResultReport record);

    int insertSelective(SubEleResultReport record);

    SubEleResultReport selectByPrimaryKey(String id);

    int updateByPrimaryKeySelective(SubEleResultReport record);

    int updateByPrimaryKey(SubEleResultReport record);
    int insertBatch(List<SubEleResultReport> list);

}