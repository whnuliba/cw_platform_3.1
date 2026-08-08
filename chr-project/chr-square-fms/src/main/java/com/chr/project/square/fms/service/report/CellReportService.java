package com.chr.project.square.fms.service.report;

import com.chr.project.square.fms.dto.CellStateDto;
import com.chr.project.square.fms.dto.CellStateParamsDto;

import java.util.List;

/**
 * @author wanghao
 * @date 2021/10/18 16:18
 * @Desc 统计电芯的服务
 * VERSION 1.0
 */
public interface CellReportService {
    List<CellStateDto.CellStateRowResult> queryCellStateCountByProcess(CellStateParamsDto params);
}
