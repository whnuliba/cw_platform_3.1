package com.chr.project.square.fms.his.mapper;

import com.chr.project.square.fms.his.entity.CoatingProcessHis;
import com.chr.project.square.fms.his.entity.DcirHis;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface DcirHisMapper {
    int deleteByPrimaryKey(String id);

    int insert(DcirHis record);

    int insertSelective(DcirHis record);

    DcirHis selectByPrimaryKey(String id);

    int updateByPrimaryKeySelective(DcirHis record);

    int updateByPrimaryKey(DcirHis record);
    int insertBatch(@Param("tbSuffix") String tbSuffix, @Param("list") List<DcirHis> list);

}