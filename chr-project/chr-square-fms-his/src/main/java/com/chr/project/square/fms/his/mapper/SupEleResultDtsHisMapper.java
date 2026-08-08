package com.chr.project.square.fms.his.mapper;

import com.chr.project.square.fms.his.entity.PointsForResultHis;
import com.chr.project.square.fms.his.entity.SupEleResultDtsHis;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SupEleResultDtsHisMapper {
    int deleteByPrimaryKey(String id);

    int insert(SupEleResultDtsHis record);

    int insertSelective(SupEleResultDtsHis record);

    SupEleResultDtsHis selectByPrimaryKey(String id);

    int updateByPrimaryKeySelective(SupEleResultDtsHis record);

    int updateByPrimaryKey(SupEleResultDtsHis record);
    int insertBatch(@Param("tbSuffix") String tbSuffix, @Param("list") List<SupEleResultDtsHis> record);
}