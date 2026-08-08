package com.chr.project.square.task.job.process.out;

import com.chr.cache.RedisClientService;
import com.chr.project.square.fms.entity.DailyEfficiencyStatistics;
import com.chr.project.square.fms.entity.DeviceStopDateTime;
import com.chr.project.square.fms.service.DailyEfficiencyStatisticsService;
import com.chr.project.square.fms.service.DeviceRealTimeStateService;
import com.chr.project.square.fms.service.DeviceStopDateTimeService;
import com.chr.project.square.task.job.process.finalList.FinalParam;
import com.chr.schedule.TaskJob;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @ProjectName: chr-platform
 * @Package: com.chr.project.square.task.job.process.out
 * @ClassName: DeviceRealAndDailyEfficiencyAndDeviceStopClean
 * @Author: "XGP"
 * @Description:
 * @Date: 2021/12/16 10:41
 * @Version: 1.0
 */
public class DeviceRealAndDailyEfficiencyAndDeviceStopClean extends TaskJob {

    @Autowired
    public RedisClientService redisClientService;
    @Autowired
    public DeviceRealTimeStateService deviceRealTimeStateService;
    @Autowired
    public DailyEfficiencyStatisticsService dailyEfficiencyStatisticsService;
    @Autowired
    public DeviceStopDateTimeService deviceStopDateTimeService;

    @Override
    protected void execute(Object scheduleType, Object scheduleCode) {
        Object o = redisClientService.get(FinalParam.SYS_PARAMS_CLEAR_DATA_DEVICEREAL_DAILYEFFICIENCY_DEVICESTOP_CLEAN);
        /**判断当前参数是否为空，为空抛出异常*/
        if(o == null || o.toString().equals("")){
            throw new RuntimeException("当前系统参数为空！");
        }
        /**删除相关参数*/
        int day = 0 - Integer.parseInt(o.toString());
        String time = FinalParam.getDate(day);
        int deleteDeviceRealTimeState = deviceRealTimeStateService.deleteByCreateTime(time);
        int deleteDailyEfficiencyStatistics = dailyEfficiencyStatisticsService.deleteByStatisticsTime(time);
        int deleteDeviceStopDateTime = deviceStopDateTimeService.deleteByCreateTime(time);
    }
}
