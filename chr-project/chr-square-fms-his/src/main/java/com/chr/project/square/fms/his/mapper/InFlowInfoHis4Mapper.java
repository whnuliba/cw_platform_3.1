package com.chr.project.square.fms.his.mapper;

import com.chr.project.square.fms.his.entity.InFlowInfoHis2;
import com.chr.project.square.fms.his.entity.InFlowInfoHis4;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface InFlowInfoHis4Mapper {
    int deleteByPrimaryKey(String id);

    int insert(InFlowInfoHis4 record);

    int insertBatch(@Param("tbSuffix") String tbSuffix, @Param("list")List<InFlowInfoHis4> record);

    int insertSelective(InFlowInfoHis4 record);

    InFlowInfoHis4 selectByPrimaryKey(String id);

    int updateByPrimaryKeySelective(InFlowInfoHis4 record);

    int updateByPrimaryKey(InFlowInfoHis4 record);
}