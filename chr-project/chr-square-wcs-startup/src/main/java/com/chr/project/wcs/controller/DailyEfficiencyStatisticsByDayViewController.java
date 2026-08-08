package com.chr.project.wcs.controller;

import com.chr.base.BaseController;
import com.chr.common.result.ResponseEntity;
import com.chr.project.square.wcs.entity.DailyEfficiencyStatisticsByDayView;
import com.chr.project.square.wcs.service.DailyEfficiencyStatisticsByDayViewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("dailyefficiencystatisticsbydayview")
public class DailyEfficiencyStatisticsByDayViewController extends BaseController<DailyEfficiencyStatisticsByDayViewService, DailyEfficiencyStatisticsByDayView> {

    @Autowired
    private DailyEfficiencyStatisticsByDayViewService dailyefficiencystatisticsbydayviewService;

    @Override
    protected DailyEfficiencyStatisticsByDayViewService service() {
        return dailyefficiencystatisticsbydayviewService;
    }

    @GetMapping("guest/" + "getHomeAllData")
    public ResponseEntity getHomeAllData() {
        return ResponseEntity.success(dailyefficiencystatisticsbydayviewService.getHomeAllData());
    }
}
