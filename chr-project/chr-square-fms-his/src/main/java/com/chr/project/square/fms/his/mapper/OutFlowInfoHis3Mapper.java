package com.chr.project.square.fms.his.mapper;

import com.chr.project.square.fms.his.entity.OutFlowInfoHis2;
import com.chr.project.square.fms.his.entity.OutFlowInfoHis3;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface OutFlowInfoHis3Mapper {
    int deleteByPrimaryKey(String id);

    int insert(OutFlowInfoHis3 record);

    int insertSelective(OutFlowInfoHis3 record);

    OutFlowInfoHis3 selectByPrimaryKey(String id);

    int updateByPrimaryKeySelective(OutFlowInfoHis3 record);

    int updateByPrimaryKey(OutFlowInfoHis3 record);
    int insertBatch(@Param("tbSuffix") String tbSuffix, @Param("list") List<OutFlowInfoHis3> record);
}