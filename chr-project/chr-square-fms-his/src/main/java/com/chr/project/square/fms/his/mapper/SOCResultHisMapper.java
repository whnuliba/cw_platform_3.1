package com.chr.project.square.fms.his.mapper;

import com.chr.project.square.fms.his.entity.SOCResultHis;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SOCResultHisMapper {
    int deleteByPrimaryKey(String id);

    int insert(SOCResultHis record);

    int insertSelective(SOCResultHis record);

    SOCResultHis selectByPrimaryKey(String id);

    int updateByPrimaryKeySelective(SOCResultHis record);

    int updateByPrimaryKey(SOCResultHis record);
}