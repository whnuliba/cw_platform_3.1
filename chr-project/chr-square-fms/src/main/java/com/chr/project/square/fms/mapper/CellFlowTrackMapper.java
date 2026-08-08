package com.chr.project.square.fms.mapper;

import com.chr.project.square.fms.entity.CellFlowTrack;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

@Mapper
@Repository
public interface CellFlowTrackMapper {
    int deleteByPrimaryKey(String id);

    int insert(CellFlowTrack record);

    int insertSelective(CellFlowTrack record);

    CellFlowTrack selectByPrimaryKey(String id);

    int updateByPrimaryKeySelective(CellFlowTrack record);

    int updateByPrimaryKey(CellFlowTrack record);
}