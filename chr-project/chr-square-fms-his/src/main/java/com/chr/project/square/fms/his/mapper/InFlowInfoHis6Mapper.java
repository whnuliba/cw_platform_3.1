package com.chr.project.square.fms.his.mapper;

import com.chr.project.square.fms.his.entity.InFlowInfoHis6;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface InFlowInfoHis6Mapper {
    int deleteByPrimaryKey(String id);

    int insert(InFlowInfoHis6 record);

    int insertBatch(@Param("tbSuffix") String tbSuffix, @Param("list")List<InFlowInfoHis6> record);

    int insertSelective(InFlowInfoHis6 record);

    InFlowInfoHis6 selectByPrimaryKey(String id);

    int updateByPrimaryKeySelective(InFlowInfoHis6 record);

    int updateByPrimaryKey(InFlowInfoHis6 record);
}