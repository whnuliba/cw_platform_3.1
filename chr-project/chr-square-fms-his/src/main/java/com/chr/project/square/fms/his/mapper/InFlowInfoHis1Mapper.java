package com.chr.project.square.fms.his.mapper;

import com.chr.project.square.fms.his.entity.HecheckProcessHis;
import com.chr.project.square.fms.his.entity.InFlowInfoHis1;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface InFlowInfoHis1Mapper {
    int deleteByPrimaryKey(String id);

    int insert(InFlowInfoHis1 record);

    int insertSelective(InFlowInfoHis1 record);

    InFlowInfoHis1 selectByPrimaryKey(String id);

    int updateByPrimaryKeySelective(InFlowInfoHis1 record);

    int updateByPrimaryKey(InFlowInfoHis1 record);

    int insertBatch(@Param("tbSuffix") String tbSuffix, @Param("list") List<InFlowInfoHis1> list);

}