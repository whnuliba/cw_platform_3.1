package com.chr.project.square.fms.his.mapper;

import com.chr.project.square.fms.his.entity.InFlowInfoHis7;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface InFlowInfoHis7Mapper {
    int deleteByPrimaryKey(String id);

    int insert(InFlowInfoHis7 record);

    int insertBatch(@Param("tbSuffix") String tbSuffix, @Param("list")List<InFlowInfoHis7> record);

    int insertSelective(InFlowInfoHis7 record);

    InFlowInfoHis7 selectByPrimaryKey(String id);

    int updateByPrimaryKeySelective(InFlowInfoHis7 record);

    int updateByPrimaryKey(InFlowInfoHis7 record);
}