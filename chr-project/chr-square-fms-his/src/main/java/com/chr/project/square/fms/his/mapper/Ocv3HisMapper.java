package com.chr.project.square.fms.his.mapper;

import com.chr.project.square.fms.his.entity.Ocv2His;
import com.chr.project.square.fms.his.entity.Ocv3His;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface Ocv3HisMapper {
    int deleteByPrimaryKey(String id);

    int insert(Ocv3His record);

    int insertSelective(Ocv3His record);

    Ocv3His selectByPrimaryKey(String id);

    int updateByPrimaryKeySelective(Ocv3His record);

    int updateByPrimaryKey(Ocv3His record);
    int insertBatch(@Param("tbSuffix") String tbSuffix, @Param("list") List<Ocv3His> record);
}