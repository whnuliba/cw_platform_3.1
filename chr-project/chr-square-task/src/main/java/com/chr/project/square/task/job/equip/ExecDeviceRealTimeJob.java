package com.chr.project.square.task.job.equip;

import com.chr.base.BaseUtil;
import com.chr.common.Constant;
import com.chr.common.utils.LogUtils;
import com.chr.project.square.fms.entity.DeviceInfo;
import com.chr.project.square.fms.entity.DeviceRealTimeState;
import com.chr.project.square.fms.entity.DeviceStopDateTime;
import com.chr.project.square.fms.pojo.DeviceRunningTimePojo;
import com.chr.project.square.fms.service.DeviceInfoService;
import com.chr.project.square.fms.service.DeviceRealTimeStateService;
import com.chr.project.square.fms.service.DeviceStopDateTimeService;
import com.chr.schedule.TaskJob;
import org.springframework.beans.factory.annotation.Autowired;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 统计前一天的设备效率
 * @author wanghao
 * @Date 2021-11-30
 */
public class ExecDeviceRealTimeJob  extends TaskJob {
    @Autowired
    private DeviceRealTimeStateService deviceRealTimeStateService;
    @Autowired
    private DeviceStopDateTimeService deviceStopDateTimeService;
    @Autowired
    private DeviceInfoService deviceInfoService;
    @Override
    protected void execute(Object scheduleType, Object scheduleCode) {

        List<DeviceRealTimeState> realTimeStates = null;
        /**获取上一个小时的最后一次的状态是否是报警或停机，若是需要记录时间
         *若上一个小时的最后一次是运行或者待机，那么是需要机路当前小时的第一次信息是报警或停机，若当前小时报警或停机，那么整小时段全时段运行
         *若上一次最后一次是停机或报警，那么需要记录当前小时的运行，若真个小时段吴运行或待机，整小时段全部停机
        */
         //5分钟统计一次
         //获取精确到小时的时间格式
        List<String> devices = new ArrayList<>();
         String pattern = "yyyy-MM-dd HH";
        String patternDay = "yyyy-MM-dd";
         SimpleDateFormat dateFormat = new SimpleDateFormat(pattern);
        SimpleDateFormat dateFormatDay = new SimpleDateFormat(patternDay);

        //获取所有的设备信息
        List<DeviceInfo> deviceInfos = deviceInfoService.getAllDeviceInfo();
        LogUtils.getInstance(this.getClass()).info("=====================设备停机统计时长计算开始==================================");
        for (DeviceInfo device :deviceInfos){
            //停机时长
            Long stopLen = 0L;
            //开机时长
            Long bootLen = 0L;
            Long startTime = null;
            //获取最后一个小时
            Calendar currCalendar = Calendar.getInstance();
            //统计上一个小时最后一次报警
            currCalendar.setTime(new Date());
            currCalendar.add(Calendar.HOUR_OF_DAY,-1);
            String currStr = dateFormat.format(currCalendar.getTime());
            String currStrDay =dateFormatDay.format(currCalendar.getTime());
            int currHour = currCalendar.get(Calendar.HOUR_OF_DAY); // 24小时制
            //判断是否已经计算过
            int count = deviceStopDateTimeService.selectByStatisticalHour(currStr,device.getId());
            if(count>0)
                continue;
            boolean isStop = false;
            //获取上一个小时最后一次报警或者停机时间
             List<DeviceRealTimeState> preDevice =null;
              int i = 2;
              while (true){
                  //最多循环3个小时，若3个小时都未找到一次报警，不合理。。。，则不需要统计
                  if(i>5){
                      //若大于3次还未找到一次状态信息，则认为设备已经停机
                      isStop=true;
                      break;
                  }
                  Calendar calendar = Calendar.getInstance();
                  //int hour = calendar.get(Calendar.HOUR_OF_DAY); // 24小时制
                  //统计上一个小时最后一次报警
                  calendar.setTime(new Date());
                  calendar.add(Calendar.HOUR_OF_DAY,-i);
                  String preStr = dateFormat.format(calendar.getTime());
                  preDevice = deviceRealTimeStateService.selectDrsDescByDay(preStr,device.getDeviceNo(),
                          Constant.EquipmentStates.STOP.getValue(),
                          Constant.EquipmentStates.ALARM.getValue(),
                          Constant.EquipmentStates.RUN.getValue(),
                          Constant.EquipmentStates.WAIT.getValue()
                          );
                  if(preDevice!=null && preDevice.size()>0)
                      break;
                  if(i>3) {
                      try {
                          Thread.sleep(30);
                      } catch (InterruptedException e) {
                          LogUtils.getInstance(this.getClass()).error("等待30ms失败{}",e);
                      }
                  }
                  i++;
              }
              if(preDevice!=null && preDevice.size()>0 )
                  preDevice = preDevice.stream().filter(c->c.getDeviceState().equals(Constant.EquipmentStates.ALARM.getValue()) || c.getDeviceState().equals(Constant.EquipmentStates.STOP.getValue()))
                    //降序
                    .sorted(Comparator.comparing(DeviceRealTimeState::getCreateTime).reversed())
                    .collect(Collectors.toList());

            if(preDevice!=null && preDevice.size()>0)
            {
                Date date = preDevice.get(0).getCreateTime();
                if(date!=null)
                    startTime=date.getTime();
            }
            List<DeviceRealTimeState> curr = deviceRealTimeStateService.selectDrsDescByDay(currStr,device.getDeviceNo(), Constant.EquipmentStates.STOP.getValue(),
                    Constant.EquipmentStates.ALARM.getValue(),Constant.EquipmentStates.RUN.getValue(), Constant.EquipmentStates.WAIT.getValue());
            //上一个小时时间最后一次不是报警或者停机
            //获取收到的所有运行
            List<DeviceRealTimeState> runnings = curr.stream().filter(c->c.getDeviceState().equals(Constant.EquipmentStates.RUN.getValue()) || c.getDeviceState().equals(Constant.EquipmentStates.WAIT.getValue()))
                     //升序
                     .sorted(Comparator.comparing(DeviceRealTimeState::getCreateTime))
                     //降序
                    //.sorted(Comparator.comparing(DeviceRealTimeState::getCreateTime).reversed())
                    .collect(Collectors.toList());
            //获取收到的所有报警或停机
            List<DeviceRealTimeState> alarms = curr.stream().filter(c->c.getDeviceState().equals(Constant.EquipmentStates.ALARM.getValue()) || c.getDeviceState().equals(Constant.EquipmentStates.STOP.getValue()))
                    //降序
                    .sorted(Comparator.comparing(DeviceRealTimeState::getCreateTime).reversed())
                    .collect(Collectors.toList());

            if(isStop){
                stopLen+=60*60*1000;
            }
            else if(startTime==null && alarms.size()==0 ){
                bootLen = 60*60*1000L;//60分钟
            }
            //存在报警信息
            else if(startTime==null &&alarms.size()>0){
                stopLen = calcStopLen(curr);
                //判断本小时结束的时间是否是报警或停机
                DeviceRealTimeState deviceRealTimeState =  curr.get(curr.size()-1);
                if(deviceRealTimeState.getDeviceState()!=null && (deviceRealTimeState.getDeviceState().equals(Constant.EquipmentStates.ALARM.getValue())
                 || deviceRealTimeState.getDeviceState().equals(Constant.EquipmentStates.STOP.getValue()))){
                    Calendar c = Calendar.getInstance();
                    //c.set(Calendar.HOUR_OF_DAY,c.HOUR_OF_DAY);
                    c.set(Calendar.MINUTE,0);
                    c.set(Calendar.SECOND,0);
                    c.set(Calendar.MILLISECOND,0);
                    long stop =c.getTimeInMillis();
                    long start =deviceRealTimeState.getCreateTime().getTime();
                    stopLen +=(stop-start);
                }
            }
            //整个小时都是停机
            else if(startTime!=null && runnings.size()==0){
                stopLen+=60*60*1000;
            }
            //上一个小时的最后一次是报警
            else if(startTime!=null && runnings.size()>0){
                stopLen+=calcStopLen(curr);
                DeviceRealTimeState deviceRealTimeState = runnings.get(0);
                Calendar c = Calendar.getInstance();
                c.setTime(deviceRealTimeState.getCreateTime());
                c.set(Calendar.MINUTE,0);
                c.set(Calendar.SECOND,0);
                c.set(Calendar.MILLISECOND,0);
                long start = c.getTimeInMillis();
                long stop = deviceRealTimeState.getCreateTime().getTime();
                stopLen+=(stop-start);
            }

            DeviceStopDateTime deviceStopDateTime = new DeviceStopDateTime();
            //deviceStopDateTime.saveInit();
            deviceStopDateTime.setDeviceId(device.getId());
           // deviceStopDateTime.setId(BaseUtil.getUUID());
            deviceStopDateTime.setDeviceNo(device.getDeviceNo());
            deviceStopDateTime.setStatisticalDay(currStrDay);
            deviceStopDateTime.setStatisticalHour(currStr);
            deviceStopDateTime.setHour(currHour);
            deviceStopDateTime.setRun(60*60*1000-stopLen.intValue());
            deviceStopDateTime.setStop(stopLen.intValue());
            deviceStopDateTimeService.save(deviceStopDateTime);
        }
        LogUtils.getInstance(this.getClass()).info("=====================设备停机统计时长计算结束==================================");

    }
    private Long calcStopLen( List<DeviceRealTimeState> list){
        List<DeviceRunningTimePojo> devList = new ArrayList<>();
        int alarm = 0;
        int run = 0;
        int index = 0;

        for (DeviceRealTimeState d: list){
            if(alarm<1 && (d.getDeviceState().equals(Constant.EquipmentStates.ALARM.getValue()) || d.getDeviceState().equals(Constant.EquipmentStates.STOP.getValue()))){}
            {
                DeviceRunningTimePojo deviceRunningTimePojo = new DeviceRunningTimePojo();
                deviceRunningTimePojo.setStartTime(d.getCreateTime());
                alarm++;
                run =0;
                devList.add(index,deviceRunningTimePojo);
            }
            if(alarm<1 && run<1 &&(d.getDeviceState().equals(Constant.EquipmentStates.WAIT.getValue()) || d.getDeviceState().equals(Constant.EquipmentStates.RUN.getValue()))){
                alarm=0;
                run++;
                DeviceRunningTimePojo deviceRunningTimePojo =  devList.get(index);
                deviceRunningTimePojo.setStopTime(d.getCreateTime());
                index++;
            }
        }
        //过滤没有时间的数据
        if(devList.size()==0)
            return 0L;
        devList = devList.stream().filter(c->c.getStartTime()!=null && c.getStopTime()!=null).collect(Collectors.toList());
        Long len = 0L;
        for (DeviceRunningTimePojo d :devList){
            Long start = d.getStartTime().getTime();
            Long stop =d.getStopTime().getTime();
            len+=(stop-start);
        }
        return len;
    }
}
