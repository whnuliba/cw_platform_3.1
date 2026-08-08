package com.chr.project.square.fms.service;

import com.chr.base.BaseLongService;
import com.chr.base.BaseService;
import com.chr.common.result.Page;
import com.chr.project.square.fms.dto.TwoLiquidProcessDto;
import com.chr.project.square.fms.entity.HeCheckProcess;
import com.chr.project.square.fms.entity.TwoLiquidProcess;

import java.util.List;

/**
 * @author wanghao
 * @date 2021/6/30 8:29
 * VERSION 1.0
 */
public interface TwoLiquidProcessService  extends BaseLongService<TwoLiquidProcess> {
    Page<TwoLiquidProcess> getTwoLiquidProcess(Page<TwoLiquidProcessDto> page);
    int batchSave(List<TwoLiquidProcess> twoLiquidProcesses);
}
