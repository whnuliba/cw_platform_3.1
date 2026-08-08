package com.chr.project.square.fms.his.mapper;

import com.chr.project.square.fms.his.entity.Ocv1His;
import com.chr.project.square.fms.his.entity.Ocv2His;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface Ocv2HisMapper {
    int deleteByPrimaryKey(String id);

    int insert(Ocv2His record);

    int insertSelective(Ocv2His record);

    Ocv2His selectByPrimaryKey(String id);

    int updateByPrimaryKeySelective(Ocv2His record);

    int updateByPrimaryKey(Ocv2His record);
    int insertBatch(@Param("tbSuffix") String tbSuffix, @Param("list") List<Ocv2His> record);
}