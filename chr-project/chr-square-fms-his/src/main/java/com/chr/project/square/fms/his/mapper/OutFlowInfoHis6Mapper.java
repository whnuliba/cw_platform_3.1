package com.chr.project.square.fms.his.mapper;

import com.chr.project.square.fms.his.entity.OutFlowInfoHis6;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface OutFlowInfoHis6Mapper {
    int deleteByPrimaryKey(String id);

    int insert(OutFlowInfoHis6 record);

    int insertSelective(OutFlowInfoHis6 record);

    OutFlowInfoHis6 selectByPrimaryKey(String id);

    int updateByPrimaryKeySelective(OutFlowInfoHis6 record);

    int updateByPrimaryKey(OutFlowInfoHis6 record);
    int insertBatch(@Param("tbSuffix") String tbSuffix, @Param("list") List<OutFlowInfoHis6> record);
}