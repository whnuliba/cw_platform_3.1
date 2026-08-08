package com.chr.project.square.fms.his.mapper;

import com.chr.project.square.fms.his.entity.InFlowInfoHis4;
import com.chr.project.square.fms.his.entity.InFlowInfoHis5;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface InFlowInfoHis5Mapper {
    int deleteByPrimaryKey(String id);

    int insert(InFlowInfoHis5 record);

    int insertBatch(@Param("tbSuffix") String tbSuffix, @Param("list")List<InFlowInfoHis5> record);

    int insertSelective(InFlowInfoHis5 record);

    InFlowInfoHis5 selectByPrimaryKey(String id);

    int updateByPrimaryKeySelective(InFlowInfoHis5 record);

    int updateByPrimaryKey(InFlowInfoHis5 record);
}