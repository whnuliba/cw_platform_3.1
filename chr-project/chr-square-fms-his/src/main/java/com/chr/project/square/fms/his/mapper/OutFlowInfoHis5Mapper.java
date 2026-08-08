package com.chr.project.square.fms.his.mapper;

import com.chr.project.square.fms.his.entity.OutFlowInfoHis4;
import com.chr.project.square.fms.his.entity.OutFlowInfoHis5;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface OutFlowInfoHis5Mapper {
    int deleteByPrimaryKey(String id);

    int insert(OutFlowInfoHis5 record);

    int insertSelective(OutFlowInfoHis5 record);

    OutFlowInfoHis5 selectByPrimaryKey(String id);

    int updateByPrimaryKeySelective(OutFlowInfoHis5 record);

    int updateByPrimaryKey(OutFlowInfoHis5 record);
    int insertBatch(@Param("tbSuffix") String tbSuffix, @Param("list") List<OutFlowInfoHis5> record);
}