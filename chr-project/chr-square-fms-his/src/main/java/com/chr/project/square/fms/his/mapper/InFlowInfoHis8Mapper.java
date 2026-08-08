package com.chr.project.square.fms.his.mapper;

import com.chr.project.square.fms.his.entity.InFlowInfoHis8;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface InFlowInfoHis8Mapper {
    int deleteByPrimaryKey(String id);

    int insert(InFlowInfoHis8 record);

    int insertBatch(@Param("tbSuffix") String tbSuffix, @Param("list")List<InFlowInfoHis8> record);

    int insertSelective(InFlowInfoHis8 record);

    InFlowInfoHis8 selectByPrimaryKey(String id);

    int updateByPrimaryKeySelective(InFlowInfoHis8 record);

    int updateByPrimaryKey(InFlowInfoHis8 record);
}