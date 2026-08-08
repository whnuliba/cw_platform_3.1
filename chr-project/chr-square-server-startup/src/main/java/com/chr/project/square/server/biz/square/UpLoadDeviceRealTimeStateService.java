package com.chr.project.square.server.biz.square;

import com.chr.base.BaseUtil;
import com.chr.common.ApplicationContextUtils;
import com.chr.common.ErrorCode;
import com.chr.common.StringUtil;
import com.chr.common.result.ResponseEntity;

import com.chr.project.square.fms.entity.DeviceRealTimeState;
import com.chr.project.square.fms.service.DeviceInfoService;
import com.chr.project.square.fms.service.DeviceRealTimeStateService;
import com.chr.project.square.server.AbstractDeviceParse;
import com.chr.project.square.server.MyConstant;
import com.chr.project.square.fms.dto.upload.UpLoadDeviceRealTimeStateDto;
import com.chr.project.square.server.monitor.MonitorService;
import org.springframework.beans.factory.annotation.Autowired;

import java.text.MessageFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
/**
 * 设备上传实时状态
 * 1.根据设备编号查询FMS是否存在该设备（需要存在）
 * 2.将信息写入redis
 * 3.将信息插入DeviceRealTimeState
 */
public class UpLoadDeviceRealTimeStateService extends AbstractDeviceParse<UpLoadDeviceRealTimeStateDto> {
    @Autowired
    private DeviceRealTimeStateService deviceRealTimeStateService;
    @Autowired
    private DeviceInfoService deviceInfoService;
    @Override
    protected ResponseEntity<Object> execute(UpLoadDeviceRealTimeStateDto device) {

        if(device == null)
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);

        String  deviceID =  deviceInfoService.getDeviceIDByNo(device.getDeviceNo());

        if(deviceID == null || !StringUtil.isNoneEmpty(deviceID))
            return  ResponseEntity.error(MessageFormat.format("当前设备{0}在FMS系统不存在 ",device.getDeviceNo()));
        MonitorService monitorService = (MonitorService) ApplicationContextUtils.getBean("deviceMonitorService");
        Map<String,String> map = new HashMap<>();
        map.put(MyConstant.DEVICE_STATE_MONITOR + device.getDeviceNo(),device.getDeviceState().toString());
        monitorService.createStateMonitor(map);//将数据插入redis

        DeviceRealTimeState deviceRealTimeState = new DeviceRealTimeState();
        deviceRealTimeState.setDeviceId(deviceID);
        deviceRealTimeState.setDeviceNo(device.getDeviceNo());
        deviceRealTimeState.setDeviceState(device.getDeviceState());
        deviceRealTimeState.setStateCode(device.getStateCode());
        deviceRealTimeState.setCreateTime(device.getCreateTime()==null?new Date():device.getCreateTime());
        deviceRealTimeState.setId(BaseUtil.getUUID());
//        DeviceRealTimeState data =  deviceRealTimeStateService.selectByDeviceNo(device.getDeviceNo());
//        if(data != null)
        deviceRealTimeState.setId(BaseUtil.getUUID());
        return ResponseEntity.success(deviceRealTimeStateService.save(deviceRealTimeState));
    }
}
