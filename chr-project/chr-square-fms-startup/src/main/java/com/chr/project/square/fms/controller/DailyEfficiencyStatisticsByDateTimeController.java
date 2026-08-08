package com.chr.project.square.fms.controller;

import com.chr.common.result.ResponseEntity;
import com.chr.project.square.fms.entity.DailyEfficiencyStatisticsByDateTime;
import com.chr.project.square.fms.service.DailyEfficiencyStatisticsByDateTimeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @ProjectName: chr-platform
 * @Package: com.chr.project.square.fms.controller
 * @ClassName: DailyEfficiencyStatisticsByDateTimeController
 * @Author: "XGP"
 * @Description:
 * @Date: 2021/12/15 14:56
 * @Version: 1.0
 */
@RestController
@RequestMapping("dailyefficiencystatisticsbydatetime")
public class DailyEfficiencyStatisticsByDateTimeController {
    @Autowired
    private DailyEfficiencyStatisticsByDateTimeService dailyEfficiencyStatisticsByDateTimeService;

    @PostMapping("guest/" + "getDailyEfficiencyStatisticsByDateTime")
    public ResponseEntity getDailyEfficiencyStatisticsByDateTime(@RequestBody DailyEfficiencyStatisticsByDateTime record) {
        return ResponseEntity.success(dailyEfficiencyStatisticsByDateTimeService.getDailyEfficiencyStatisticsByDateTime(record));
    }

    @PostMapping("guest/" + "getNgDts")
    public ResponseEntity getNgDts(@RequestBody DailyEfficiencyStatisticsByDateTime record) {
        return ResponseEntity.success(dailyEfficiencyStatisticsByDateTimeService.getNgDts(record));
    }



}
