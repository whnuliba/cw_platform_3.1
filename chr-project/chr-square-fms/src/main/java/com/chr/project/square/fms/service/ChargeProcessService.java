package com.chr.project.square.fms.service;

import com.chr.base.BaseService;
import com.chr.common.result.Page;
import com.chr.project.square.fms.dto.ChargeProcessDto;
import com.chr.project.square.fms.entity.ChargeProcess;

public interface ChargeProcessService extends BaseService<ChargeProcess> {

     Page<ChargeProcess> getChargeProcess(Page<ChargeProcessDto> page);
}