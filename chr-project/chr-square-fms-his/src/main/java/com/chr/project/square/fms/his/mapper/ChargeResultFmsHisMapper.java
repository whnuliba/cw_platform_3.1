package com.chr.project.square.fms.his.mapper;

import com.chr.base.BaseMapper;
import com.chr.project.square.fms.his.entity.ChargeResultFmsHis;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ChargeResultFmsHisMapper extends BaseMapper {
    int insert(ChargeResultFmsHis record);

    int insertSelective(ChargeResultFmsHis record);
}