package com.chr.project.square.fms.his.mapper;

import com.chr.project.square.fms.his.entity.LaserWeldHis;
import com.chr.project.square.fms.his.entity.Ocv1His;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface Ocv1HisMapper {
    int deleteByPrimaryKey(String id);

    int insert(Ocv1His record);

    int insertSelective(Ocv1His record);

    Ocv1His selectByPrimaryKey(String id);

    int updateByPrimaryKeySelective(Ocv1His record);

    int updateByPrimaryKey(Ocv1His record);
    int insertBatch(@Param("tbSuffix") String tbSuffix, @Param("list") List<Ocv1His> record);
}
