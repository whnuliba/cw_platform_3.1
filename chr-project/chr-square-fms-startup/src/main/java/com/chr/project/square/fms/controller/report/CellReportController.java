package com.chr.project.square.fms.controller.report;

import com.chr.common.ErrorCode;
import com.chr.common.Request;
import com.chr.common.StringUtil;
import com.chr.common.result.ResponseEntity;
import com.chr.project.square.fms.common.FmsUrlConstant;
import com.chr.project.square.fms.dto.CellStateDto;
import com.chr.project.square.fms.dto.CellStateParamsDto;
import com.chr.project.square.fms.service.report.CellReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author wanghao
 * @date 2021/10/18 16:22
 * VERSION 1.0
 */
@RestController
@RequestMapping(FmsUrlConstant.FMS_REPORT)
public class CellReportController {
    @Autowired
    private CellReportService cellReportService;

    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH + FmsUrlConstant.FMS_CELL_STATE_REPORT)
    public ResponseEntity queryCellStateCountByProcess(@RequestBody Request<CellStateParamsDto> data) {
        if (data == null)
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        if (data.getData().getBTime() == null || data.getData().getETime() == null || !StringUtil.isNoneEmpty(data.getData().getLineId()))
            return ResponseEntity.error("开始时间，结束时间，线体都不能为空");
        return ResponseEntity.success(cellReportService.queryCellStateCountByProcess(data.getData()));
    }
}
