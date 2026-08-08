package com.chr.project.square.fms.service;

import com.chr.base.BaseLongService;
import com.chr.base.BaseService;
import com.chr.common.result.Page;
import com.chr.project.square.fms.dto.LaserWeldDto;
import com.chr.project.square.fms.entity.CoatingProcess;
import com.chr.project.square.fms.entity.LaserWeld;

import java.util.List;


public interface LaserWeldService extends BaseLongService<LaserWeld> {

    Page<LaserWeld> getLaserWeld(Page<LaserWeldDto> page);
    int batchSave(List<LaserWeld> laserWelds);
}