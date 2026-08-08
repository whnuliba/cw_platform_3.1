package com.chr.project.square.fms.service;

import com.chr.base.BaseLongService;
import com.chr.base.BaseService;
import com.chr.common.result.Page;
import com.chr.project.square.fms.dto.DCIRDto;
import com.chr.project.square.fms.entity.DCIR;

import java.util.List;

public interface DCIRService extends BaseLongService<DCIR> {
     Page<DCIR> getDCIR(Page<DCIRDto> page);
    int insertBatch(List<DCIR> data);
    int handInsertBatch(List<DCIR>  data);
}
