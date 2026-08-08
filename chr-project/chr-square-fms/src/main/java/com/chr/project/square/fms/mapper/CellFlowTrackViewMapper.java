package com.chr.project.square.fms.mapper;

import com.chr.project.square.fms.entity.CellFlowTrackView;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface CellFlowTrackViewMapper {
    List<CellFlowTrackView> selectByCellId(String cellId);
}