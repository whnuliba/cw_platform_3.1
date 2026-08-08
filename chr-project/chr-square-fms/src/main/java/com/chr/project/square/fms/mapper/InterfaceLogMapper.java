package com.chr.project.square.fms.mapper;

import com.chr.base.BaseLongMapper;
import com.chr.base.BaseMapper;
import com.chr.project.square.fms.entity.InterfaceLog;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

@Mapper
@Repository
public interface InterfaceLogMapper  extends BaseLongMapper<InterfaceLog> {
    int updateByPrimaryKeyWithBLOBs(InterfaceLog record);
    int deleteByCreateTime(String time);
}