package com.chr.project.square.fms.his.mapper;

import com.chr.project.square.fms.his.entity.InFlowInfoHis1;
import com.chr.project.square.fms.his.entity.InFlowInfoHis2;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface InFlowInfoHis2Mapper {
    int deleteByPrimaryKey(String id);

    int insert(InFlowInfoHis2 record);

    int insertBatch(@Param("tbSuffix") String tbSuffix, @Param("list")List<InFlowInfoHis2> list);

    int insertSelective(InFlowInfoHis2 record);

    InFlowInfoHis2 selectByPrimaryKey(String id);

    int updateByPrimaryKeySelective(InFlowInfoHis2 record);

    int updateByPrimaryKey(InFlowInfoHis2 record);
}