package com.chr.project.square.fms.his.mapper;

import com.chr.project.square.fms.his.entity.OutFlowInfoHis1;
import com.chr.project.square.fms.his.entity.OutFlowInfoHis2;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface OutFlowInfoHis2Mapper {
    int deleteByPrimaryKey(String id);

    int insert(OutFlowInfoHis2 record);

    int insertSelective(OutFlowInfoHis2 record);

    OutFlowInfoHis2 selectByPrimaryKey(String id);

    int updateByPrimaryKeySelective(OutFlowInfoHis2 record);

    int updateByPrimaryKey(OutFlowInfoHis2 record);
    int insertBatch(@Param("tbSuffix") String tbSuffix, @Param("list") List<OutFlowInfoHis2> record);
}