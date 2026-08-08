package com.chr.project.square.fms.his.mapper;

import com.chr.project.square.fms.his.entity.CellUploadHis;
import com.chr.project.square.fms.his.entity.CoatingProcessHis;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CoatingProcessHisMapper {
    int deleteByPrimaryKey(String id);

    int insert(CoatingProcessHis record);

    int insertSelective(CoatingProcessHis record);

    CoatingProcessHis selectByPrimaryKey(String id);

    int updateByPrimaryKeySelective(CoatingProcessHis record);

    int updateByPrimaryKey(CoatingProcessHis record);
    int insertBatch(@Param("tbSuffix") String tbSuffix, @Param("list") List<CoatingProcessHis> list);
}