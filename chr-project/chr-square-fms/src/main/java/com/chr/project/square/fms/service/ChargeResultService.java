package com.chr.project.square.fms.service;

import com.chr.base.BaseLongService;
import com.chr.base.BaseService;
import com.chr.common.result.Page;
import com.chr.project.square.fms.dto.ChargeResultDto;
import com.chr.project.square.fms.entity.ChargeResult;
import com.chr.project.square.fms.entity.ChargeResultDts;

import java.util.List;

/**
 * @author wanghao
 * @date 2021/8/12 14:07
 * VERSION 1.0
 */
public interface ChargeResultService extends BaseLongService<ChargeResult> {
    int insertBatch(List<ChargeResult> hed, List<ChargeResultDts> dts);
    int insertBatch(List<ChargeResult> hed);
    public Page<ChargeResult> getChargeResult(Page<ChargeResultDto> page);
    int handInsertBatch(List<ChargeResult> hed, List<ChargeResultDts> dts);
}
