package com.chr.project.square.fms.his.mapper;

import com.chr.project.square.fms.his.entity.InFlowInfoHis5;
import com.chr.project.square.fms.his.entity.LaserWeldHis;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface LaserWeldHisMapper {
    int deleteByPrimaryKey(String id);

    int insert(LaserWeldHis record);

    int insertSelective(LaserWeldHis record);

    LaserWeldHis selectByPrimaryKey(String id);

    int updateByPrimaryKeySelective(LaserWeldHis record);

    int updateByPrimaryKey(LaserWeldHis record);
    int insertBatch(@Param("tbSuffix") String tbSuffix, @Param("list") List<LaserWeldHis> record);

}