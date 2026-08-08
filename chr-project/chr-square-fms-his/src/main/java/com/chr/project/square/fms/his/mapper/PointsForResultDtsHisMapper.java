package com.chr.project.square.fms.his.mapper;

import com.chr.project.square.fms.his.entity.OutFlowInfoHis5;
import com.chr.project.square.fms.his.entity.PointsForResultDtsHis;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface PointsForResultDtsHisMapper {
    int deleteByPrimaryKey(String id);

    int insert(PointsForResultDtsHis record);

    int insertSelective(PointsForResultDtsHis record);

    PointsForResultDtsHis selectByPrimaryKey(String id);

    int updateByPrimaryKeySelective(PointsForResultDtsHis record);

    int updateByPrimaryKey(PointsForResultDtsHis record);
    int insertBatch(@Param("tbSuffix") String tbSuffix, @Param("list") List<PointsForResultDtsHis> record);
}