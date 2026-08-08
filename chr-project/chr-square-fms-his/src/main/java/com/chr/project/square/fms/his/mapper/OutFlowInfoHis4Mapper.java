package com.chr.project.square.fms.his.mapper;

import com.chr.project.square.fms.his.entity.OutFlowInfoHis3;
import com.chr.project.square.fms.his.entity.OutFlowInfoHis4;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface OutFlowInfoHis4Mapper {
    int deleteByPrimaryKey(String id);

    int insert(OutFlowInfoHis4 record);

    int insertSelective(OutFlowInfoHis4 record);

    OutFlowInfoHis4 selectByPrimaryKey(String id);

    int updateByPrimaryKeySelective(OutFlowInfoHis4 record);

    int updateByPrimaryKey(OutFlowInfoHis4 record);
    int insertBatch(@Param("tbSuffix") String tbSuffix, @Param("list") List<OutFlowInfoHis4> record);
}