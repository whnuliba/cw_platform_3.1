package com.chr.project.square.fms.his.mapper;

import com.chr.project.square.fms.his.entity.Ocv3His;
import com.chr.project.square.fms.his.entity.OutFlowInfoHis1;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface OutFlowInfoHis1Mapper {
    int deleteByPrimaryKey(String id);

    int insert(OutFlowInfoHis1 record);

    int insertSelective(OutFlowInfoHis1 record);

    OutFlowInfoHis1 selectByPrimaryKey(String id);

    int updateByPrimaryKeySelective(OutFlowInfoHis1 record);

    int updateByPrimaryKey(OutFlowInfoHis1 record);
    int insertBatch(@Param("tbSuffix") String tbSuffix, @Param("list") List<OutFlowInfoHis1> record);
}