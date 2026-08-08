package com.chr.project.square.fms.service;

import com.chr.base.BaseLongService;
import com.chr.base.BaseService;
import com.chr.common.result.Page;
import com.chr.project.square.fms.dto.CoatingProcessDto;
import com.chr.project.square.fms.entity.CoatingProcess;

import java.util.List;


public interface CoatingProcessService extends BaseLongService<CoatingProcess> {

     Page<CoatingProcess> getCoatingProcess(Page<CoatingProcessDto> page);
     int batchSave(List<CoatingProcess> coatingProcesss);
}
