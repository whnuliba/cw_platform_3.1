package com.chr.project.square.server.biz.square;

import com.chr.common.ApplicationContextUtils;
import com.chr.common.ErrorCode;
import com.chr.common.StringUtil;
import com.chr.common.result.ResponseEntity;
import com.chr.project.square.fms.dto.upload.UploadDevicePerformanceDto;
import com.chr.project.square.fms.entity.DevicePerformance;
import com.chr.project.square.fms.service.DeviceInfoService;
import com.chr.project.square.fms.service.DevicePerformanceService;
import com.chr.project.square.server.AbstractDeviceParse;
import com.chr.project.square.server.MyConstant;
import com.chr.project.square.server.monitor.MonitorService;
import org.springframework.beans.factory.annotation.Autowired;

import java.text.MessageFormat;
import java.util.HashMap;
import java.util.Map;

public class UploadDevicePerformanceService extends AbstractDeviceParse<UploadDevicePerformanceDto> {
    @Autowired
    private DeviceInfoService deviceInfoService;
    @Autowired
    private DevicePerformanceService devicePerformanceService;
    @Override
    protected ResponseEntity<Object> execute(UploadDevicePerformanceDto device) {
        if(device == null)
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);

        String  deviceID =  deviceInfoService.getDeviceIDByNo(device.getDeviceNo());
        if(deviceID == null || !StringUtil.isNoneEmpty(deviceID))
            return  ResponseEntity.error(MessageFormat.format("当前设备{0}在FMS系统不存在 ",device.getDeviceNo()));
        DevicePerformance uploadData = device;
        MonitorService monitorService = (MonitorService) ApplicationContextUtils.getBean("deviceMonitorService");
        Map<String,String> map = new HashMap<>();
        map.put(MyConstant.DEVICE_OEE_MONITOR + device.getDeviceNo(),device.getOEE().toString());
        monitorService.createStateMonitor(map);//将数据插入redis
        DevicePerformance data =  devicePerformanceService.selectByDeviceNo(device.getDeviceNo());
        if(data != null)
            uploadData.setId(data.getId());
        devicePerformanceService.save(uploadData);
        return null;
    }
}
