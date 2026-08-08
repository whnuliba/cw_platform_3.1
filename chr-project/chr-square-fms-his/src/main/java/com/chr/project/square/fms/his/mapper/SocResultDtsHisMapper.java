package com.chr.project.square.fms.his.mapper;

import com.chr.project.square.fms.his.entity.SocResultDtsHis;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SocResultDtsHisMapper {
    int deleteByPrimaryKey(String id);

    int insert(SocResultDtsHis record);

    int insertSelective(SocResultDtsHis record);

    SocResultDtsHis selectByPrimaryKey(String id);

    int updateByPrimaryKeySelective(SocResultDtsHis record);

    int updateByPrimaryKey(SocResultDtsHis record);
}