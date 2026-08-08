package com.chr.project.square.fms.his.mapper;

import com.chr.project.square.fms.his.entity.DcirHis;
import com.chr.project.square.fms.his.entity.HecheckProcessHis;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface HecheckProcessHisMapper {
    int deleteByPrimaryKey(String id);

    int insert(HecheckProcessHis record);

    int insertSelective(HecheckProcessHis record);

    HecheckProcessHis selectByPrimaryKey(String id);

    int updateByPrimaryKeySelective(HecheckProcessHis record);

    int updateByPrimaryKey(HecheckProcessHis record);
    int insertBatch(@Param("tbSuffix") String tbSuffix, @Param("list") List<HecheckProcessHis> list);

}