package com.chr.project.square.server.biz.square;

import com.chr.base.BaseUtil;
import com.chr.common.ApplicationContextUtils;
import com.chr.common.ErrorCode;
import com.chr.common.StringUtil;
import com.chr.common.result.ResponseEntity;
import com.chr.project.square.fms.entity.DeviceAlarm;
import com.chr.project.square.fms.service.DeviceAlarmService;
import com.chr.project.square.fms.service.DeviceInfoService;
import com.chr.project.square.server.AbstractDeviceParse;
import com.chr.project.square.server.MyConstant;
import com.chr.project.square.fms.dto.upload.UploadDeviceAlarmDto;
import com.chr.project.square.server.monitor.MonitorService;
import org.springframework.beans.factory.annotation.Autowired;

import java.text.MessageFormat;
import java.util.HashMap;
import java.util.Map;
/**
 * 设备上传报警
 * 1.根据设备编号查询FMS是否存在该设备（需要存在）
 * 2.将报警信息写入redis
 * 3.将报警信息插入DeviceAlarm
 */
public class UploadDeviceAlarmService extends AbstractDeviceParse<UploadDeviceAlarmDto> {
    @Autowired
    private DeviceAlarmService deviceAlarmService;
    @Autowired
    private DeviceInfoService deviceInfoService;
    @Override
    protected ResponseEntity<Object> execute(UploadDeviceAlarmDto device) {

        if(device == null)
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        String  deviceID =  deviceInfoService.getDeviceIDByNo(device.getDeviceNo());
        if(deviceID == null || !StringUtil.isNoneEmpty(deviceID))
            return  ResponseEntity.error(MessageFormat.format("当前设备{0}在FMS系统不存在 ",device.getDeviceNo()));
        MonitorService monitorService = (MonitorService) ApplicationContextUtils.getBean("deviceMonitorService");
        Map<String,String> map = new HashMap<>();
        map.put(MyConstant.DEVICE_ALARM_MONITOR + device.getDeviceNo(),device.getAlarmName());
        monitorService.createStateMonitor(map);//将数据插入redis

        DeviceAlarm alarm = new DeviceAlarm();
        alarm.setAlarmCode(device.getAlarmCode());
        alarm.setAlarmName(device.getAlarmName());
        alarm.setAlarmType(device.getAlarmType());
        alarm.setDeviceNo(device.getDeviceNo());
        alarm.setCreateTime(device.getCreateTime());
        alarm.setId(BaseUtil.getUUID());
        return ResponseEntity.success(deviceAlarmService.save(alarm));
    }
}
