package com.chr.project.square.fms.controller.report;

import com.chr.common.ErrorCode;
import com.chr.common.Request;
import com.chr.common.result.Page;
import com.chr.common.result.ResponseEntity;
import com.chr.project.square.fms.common.FmsUrlConstant;
import com.chr.project.square.fms.dto.DailyEfficiencyStatisticsDto;
import com.chr.project.square.fms.entity.DailyEfficiencyStatistics;
import com.chr.project.square.fms.service.DailyEfficiencyStatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(FmsUrlConstant.FMS_REPORT)
public class DailyEfficiencyStatisticsReportController {
    @Autowired
    private DailyEfficiencyStatisticsService dailyEfficiencyStatisticsService;
    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH + FmsUrlConstant.FMS_DAILY_EFFICIENCY_STATISTICS_REPORT)
    public ResponseEntity<DailyEfficiencyStatistics> queryDailyEfficiencyStatistics(@RequestBody Page<DailyEfficiencyStatisticsDto> data){
        if (data == null)
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        return ResponseEntity.success(dailyEfficiencyStatisticsService.selectByTime(data));
    }
}
