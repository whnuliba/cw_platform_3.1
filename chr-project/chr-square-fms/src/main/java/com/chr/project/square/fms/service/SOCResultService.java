package com.chr.project.square.fms.service;

import com.chr.base.BaseLongService;
import com.chr.base.BaseService;
import com.chr.common.result.Page;
import com.chr.project.square.fms.dto.SOCResultDto;
import com.chr.project.square.fms.entity.SOCResult;
import com.chr.project.square.fms.entity.SOCResultDts;

import java.util.List;


public interface SOCResultService extends BaseLongService<SOCResult> {
    Page<SOCResult> getSOCResult(Page<SOCResultDto> page);
    int insertBatch(List<SOCResult> hed, List<SOCResultDts> dts);
}