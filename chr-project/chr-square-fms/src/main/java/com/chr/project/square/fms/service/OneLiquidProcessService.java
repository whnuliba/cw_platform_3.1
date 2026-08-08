package com.chr.project.square.fms.service;

import com.chr.base.BaseLongService;
import com.chr.base.BaseService;
import com.chr.common.result.Page;
import com.chr.project.square.fms.dto.OneLiquidProcessDto;
import com.chr.project.square.fms.entity.OneLiquidProcess;

/**
 * @author wanghao
 * @date 2021/6/28 14:51
 * VERSION 1.0
 */
public interface OneLiquidProcessService extends BaseLongService<OneLiquidProcess> {

    public Page<OneLiquidProcess> getOneLiquidProcess(Page<OneLiquidProcessDto> page);
}
