package com.chr.project.square.fms.his.mapper;

import com.chr.base.BaseMapper;
import com.chr.project.square.fms.his.entity.HeCheckProcessFmsHis;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface HeCheckProcessFmsHisMapper extends BaseMapper {
    int insert(HeCheckProcessFmsHis record);

    int insertSelective(HeCheckProcessFmsHis record);
}