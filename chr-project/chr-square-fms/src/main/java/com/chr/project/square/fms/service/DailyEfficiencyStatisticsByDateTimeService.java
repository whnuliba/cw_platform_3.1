package com.chr.project.square.fms.service;

import com.chr.project.square.fms.entity.DailyEfficiencyStatisticsByDateTime;

import java.util.List;

/**
 * @ProjectName: chr-platform
 * @Package: com.chr.project.square.fms.service
 * @ClassName: DailyEfficiencyStatisticsByDateTimeService
 * @Author: "XGP"
 * @Description:
 * @Date: 2021/12/15 14:55
 * @Version: 1.0
 */

public interface DailyEfficiencyStatisticsByDateTimeService {
    List<DailyEfficiencyStatisticsByDateTime> getDailyEfficiencyStatisticsByDateTime(
            DailyEfficiencyStatisticsByDateTime record
    );

    List<DailyEfficiencyStatisticsByDateTime> getNgDts(
            DailyEfficiencyStatisticsByDateTime record
    );
}
