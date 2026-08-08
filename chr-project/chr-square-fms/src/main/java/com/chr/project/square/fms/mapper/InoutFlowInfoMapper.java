package com.chr.project.square.fms.mapper;

import com.chr.project.square.fms.entity.InoutFlowInfo;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

@Mapper
@Repository
public interface InoutFlowInfoMapper {
    int deleteByPrimaryKey(String id);

    int insert(InoutFlowInfo record);

    int insertSelective(InoutFlowInfo record);

    InoutFlowInfo selectByPrimaryKey(String id);

    int updateByPrimaryKeySelective(InoutFlowInfo record);

    int updateByPrimaryKey(InoutFlowInfo record);
}