package com.chr.project.square.fms.service;

import com.chr.base.BaseLongService;
import com.chr.base.BaseService;
import com.chr.common.result.Page;
import com.chr.project.square.fms.dto.SupEleResultDto;
import com.chr.project.square.fms.entity.SupEleResult;
import com.chr.project.square.fms.entity.SupEleResultDts;

import java.util.List;


public interface SupEleResultService extends BaseLongService<SupEleResult> {
    Page<SupEleResult> getSupEleResult(Page<SupEleResultDto> page);
    int insertBatch(List<SupEleResult> hed, List<SupEleResultDts> dts);
    int handInsertBatch(List<SupEleResult> hed, List<SupEleResultDts> dts);
}