package com.chr.project.square.fms.mapper;

import com.chr.base.BaseMapper;
import com.chr.common.result.Page;
import com.chr.project.square.fms.dto.PointsForProcessDto;
import com.chr.project.square.fms.entity.PointsForProcess;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface PointsForProcessMapper extends BaseMapper<PointsForProcess> {
    List<PointsForProcess> getPointsForProcess(Page<PointsForProcessDto> data);
    int getPointsForProcessTotal(Page<PointsForProcessDto> data);
}