package com.chr.project.square.fms.service;

import com.chr.base.BaseService;
import com.chr.common.result.Page;
import com.chr.project.square.fms.dto.PointsForProcessDto;
import com.chr.project.square.fms.entity.PointsForProcess;

public interface PointsForProcessService extends BaseService<PointsForProcess> {

    public Page<PointsForProcess> getPointsForProcess(Page<PointsForProcessDto> page);
}