package com.chr.project.square.fms.his.mapper;

import com.chr.project.square.fms.his.entity.SupEleResultDtsHis;
import com.chr.project.square.fms.his.entity.SupEleResultHis;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SupEleResultHisMapper {
    int deleteByPrimaryKey(String id);

    int insert(SupEleResultHis record);

    int insertSelective(SupEleResultHis record);

    SupEleResultHis selectByPrimaryKey(String id);

    int updateByPrimaryKeySelective(SupEleResultHis record);

    int updateByPrimaryKey(SupEleResultHis record);
    int insertBatch(@Param("tbSuffix") String tbSuffix, @Param("list") List<SupEleResultHis> record);

}