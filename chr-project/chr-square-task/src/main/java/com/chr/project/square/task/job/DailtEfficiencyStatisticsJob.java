package com.chr.project.square.task.job;

import com.chr.cache.RedisClientService;
import com.chr.common.utils.LogUtils;
import com.chr.multds.dynamic.DynamicDataSourceContextHolder;
import com.chr.project.square.wcs.entity.DailyEfficiencyStatisticsByDayView;
import com.chr.project.square.fms.entity.DeviceInfo;
import com.chr.project.square.wcs.service.DailyEfficiencyStatisticsByDayViewService;
import com.chr.project.square.fms.service.DailyEfficiencyStatisticsService;
import com.chr.project.square.fms.service.DeviceInfoService;
import com.chr.schedule.TaskJob;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.stream.Collectors;

public class DailtEfficiencyStatisticsJob extends TaskJob {

    @Autowired
    public RedisClientService redisClientService;

    private  String DEVICE_OEE_MONITOR = "device_oee_";

    @Autowired
    public DailyEfficiencyStatisticsService dailyEfficiencyStatisticsService;


    @Autowired
    public DailyEfficiencyStatisticsByDayViewService dailyEfficiencyStatisticsByDayViewService;

    @Autowired
    public DeviceInfoService deviceInfoService;

    @Override
    protected void execute(Object scheduleType, Object scheduleCode) {

        try {
            List<DeviceInfo> deviceInfos = deviceInfoService.getAllDeviceInfo();
            if(deviceInfos != null && deviceInfos.size() > 0)
            {
                DynamicDataSourceContextHolder.setDataSourceID("c-mes-fms-read");
                List<DailyEfficiencyStatisticsByDayView> dailyEfficiencyStatisticsByDayViews = dailyEfficiencyStatisticsByDayViewService.getDevcieDataByToday();
                DynamicDataSourceContextHolder.removeDataSourceRouterKey();
                if(dailyEfficiencyStatisticsByDayViews != null || dailyEfficiencyStatisticsByDayViews.size() > 0)
                {
                    deviceInfos.forEach(d->
                    {
                        String value = "";
                        List<DailyEfficiencyStatisticsByDayView> deviceDatas = dailyEfficiencyStatisticsByDayViews.stream().filter(f->f.getDeviceNo().equals(d.getDeviceNo())).collect(Collectors.toList());
                        if(deviceDatas != null && deviceDatas.size() >0 )
                        {
                            value = deviceDatas.get(0).getOkIncrease().toString() + "," + deviceDatas.get(0).getNGIncrease().toString();
                        }else
                        {
                            value = "0,0";
                        }
                        redisClientService.set(DEVICE_OEE_MONITOR + d.getDeviceNo(),value,60);
                    });
                }
            }

//            List<DeviceInfo> deviceInfos = deviceInfoService.getAllDeviceInfo();
//            if(deviceInfos != null && deviceInfos.size() > 0)
//
//            {
//                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
//                Date dateDay =new Date();
//                String day = dateFormat.format(dateDay);
//                List<DailyEfficiencyStatistics> dailyEfficiencyStatisticss = dailyEfficiencyStatisticsService.selectByDay(day);
//                if(dailyEfficiencyStatisticss != null || dailyEfficiencyStatisticss.size() > 0)
//                {
//                    deviceInfos.forEach(d->
//                    {
//                        String value = "";
//
//
//                        List<DailyEfficiencyStatistics> okData = dailyEfficiencyStatisticss.stream().filter(f->f.getDeviceNo().equals(d.getDeviceNo()) && f.getCellState().equals(Constant.CellStates.OK.getValue())).collect(Collectors.toList());
//                        if(okData != null && okData.size() >0 )
//                        {
//                            value = okData.get(0).getIncrease().toString();
//                        }else
//                        {
//                            value = "0";
//                        }
//                        value +=",";
//                        List<DailyEfficiencyStatistics> ngData = dailyEfficiencyStatisticss.stream().filter(f->f.getDeviceNo().equals(d.getDeviceNo()) && f.getCellState().equals(Constant.CellStates.NG.getValue())).collect(Collectors.toList());
//                        if(ngData != null && ngData.size() >0 )
//                        {
//                            value += ngData.get(0).getIncrease().toString();
//                        }else
//                        {
//                            value += "0";
//                        }
//                        redisClientService.set(DEVICE_OEE_MONITOR + d.getDeviceNo(),value,60);
//                    });
//                }
//            }
        } catch (Exception ex) {
            LogUtils.getInstance(DailtEfficiencyStatisticsJob.class).error(ex.getMessage());
        }

    }
}
