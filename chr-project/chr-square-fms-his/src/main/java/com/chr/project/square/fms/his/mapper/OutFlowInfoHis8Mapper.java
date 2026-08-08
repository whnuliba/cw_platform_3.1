package com.chr.project.square.fms.his.mapper;

import com.chr.project.square.fms.his.entity.OutFlowInfoHis8;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface OutFlowInfoHis8Mapper {
    int deleteByPrimaryKey(String id);

    int insert(OutFlowInfoHis8 record);

    int insertSelective(OutFlowInfoHis8 record);

    OutFlowInfoHis8 selectByPrimaryKey(String id);

    int updateByPrimaryKeySelective(OutFlowInfoHis8 record);

    int updateByPrimaryKey(OutFlowInfoHis8 record);
    int insertBatch(@Param("tbSuffix") String tbSuffix, @Param("list") List<OutFlowInfoHis8> record);
}