package com.chr.project.square.fms.his.mapper;

import com.chr.project.square.fms.his.entity.PointsForResultDtsHis;
import com.chr.project.square.fms.his.entity.PointsForResultHis;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface PointsForResultHisMapper {
    int deleteByPrimaryKey(String id);

    int insert(PointsForResultHis record);

    int insertSelective(PointsForResultHis record);

    PointsForResultHis selectByPrimaryKey(String id);

    int updateByPrimaryKeySelective(PointsForResultHis record);

    int updateByPrimaryKey(PointsForResultHis record);
    int insertBatch(@Param("tbSuffix") String tbSuffix, @Param("list") List<PointsForResultHis> record);
}