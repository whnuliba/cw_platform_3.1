package com.chr.project.square.fms.service;

import com.chr.base.BaseLongService;
import com.chr.base.BaseService;
import com.chr.common.result.Page;
import com.chr.project.square.fms.dto.PointsForResultDto;
import com.chr.project.square.fms.entity.PointsForResult;
import com.chr.project.square.fms.entity.PointsForResultDts;

import java.util.List;

/**
 * @author wanghao
 * @date 2021/8/12 14:07
 * VERSION 1.0
 */
public interface PointsForResultService extends BaseLongService<PointsForResult> {
    int insertBatch(List<PointsForResult> hed, List<PointsForResultDts> dts);
    public Page<PointsForResult> getPointsForResult(Page<PointsForResultDto> page);
    int handInsertBatch(List<PointsForResult> hed, List<PointsForResultDts> dts);
}

