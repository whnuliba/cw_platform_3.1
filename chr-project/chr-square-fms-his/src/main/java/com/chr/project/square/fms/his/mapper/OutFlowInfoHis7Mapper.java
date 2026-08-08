package com.chr.project.square.fms.his.mapper;

import com.chr.project.square.fms.his.entity.OutFlowInfoHis7;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface OutFlowInfoHis7Mapper {
    int deleteByPrimaryKey(String id);

    int insert(OutFlowInfoHis7 record);

    int insertSelective(OutFlowInfoHis7 record);

    OutFlowInfoHis7 selectByPrimaryKey(String id);

    int updateByPrimaryKeySelective(OutFlowInfoHis7 record);

    int updateByPrimaryKey(OutFlowInfoHis7 record);
    int insertBatch(@Param("tbSuffix") String tbSuffix, @Param("list") List<OutFlowInfoHis7> record);
}