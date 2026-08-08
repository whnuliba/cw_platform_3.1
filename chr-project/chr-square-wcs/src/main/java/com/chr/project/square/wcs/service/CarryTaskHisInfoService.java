package com.chr.project.square.wcs.service;

import com.chr.common.result.Page;
import com.chr.project.square.wcs.dto.CarryTaskinfoHisDto;
import com.chr.project.square.wcs.entity.CarryTaskPostDetail;
import com.chr.project.square.wcs.entity.CarryTaskInfoHis;
import com.chr.project.square.wcs.entity.CarryTaskPostDetailHis;

import java.util.List;

public interface CarryTaskHisInfoService  {
    Page<CarryTaskInfoHis> getCarryTaskHisInfo(Page<CarryTaskinfoHisDto> page);
    List<CarryTaskPostDetailHis> selectByTaskGroupId(String groupId);
}