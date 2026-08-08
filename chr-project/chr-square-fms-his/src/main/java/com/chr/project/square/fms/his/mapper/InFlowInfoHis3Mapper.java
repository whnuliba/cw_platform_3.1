package com.chr.project.square.fms.his.mapper;

import com.chr.project.square.fms.his.entity.InFlowInfoHis1;
import com.chr.project.square.fms.his.entity.InFlowInfoHis2;
import com.chr.project.square.fms.his.entity.InFlowInfoHis3;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface InFlowInfoHis3Mapper {
    int deleteByPrimaryKey(String id);

    int insert(InFlowInfoHis3 record);

    int insertSelective(InFlowInfoHis3 record);

    InFlowInfoHis3 selectByPrimaryKey(String id);

    int updateByPrimaryKeySelective(InFlowInfoHis3 record);

    int updateByPrimaryKey(InFlowInfoHis3 record);

    int insertBatch(@Param("tbSuffix") String tbSuffix, @Param("list") List<InFlowInfoHis3> list);

}