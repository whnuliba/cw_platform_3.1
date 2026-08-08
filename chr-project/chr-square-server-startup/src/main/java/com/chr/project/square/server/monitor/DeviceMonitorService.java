package com.chr.project.square.server.monitor;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.chr.cache.RedisClientService;
import com.chr.common.ErrorCode;
import com.chr.common.StringUtil;
import com.chr.common.result.ResponseEntity;
import com.chr.common.utils.LogUtils;
import com.chr.project.square.server.MyConstant;
import com.chr.project.square.server.dto.ChargeMonitorDto;
import com.chr.project.square.server.dto.DeviceMonitorDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.Collator;
import java.util.*;

@Service("deviceMonitorService")
public class DeviceMonitorService  implements MonitorService{

    private static long DEFAULT_EXPIRE = 60*60;
    @Autowired
    private RedisClientService redisClientService;
    @Override
    public ResponseEntity getDataMonitor(String device) {
        return null;
    }

    @Override
    public ResponseEntity createDataMonitor(Object t) {
        return null;
    }

    @Override
    public ResponseEntity createStateMonitor(Object t) {
        //long a = System.currentTimeMillis();
        try {
            Map map = JSONObject.parseObject(JSONObject.toJSONString(t), Map.class);
            for(Object entry :map.keySet())
            {
                if(entry != null)
                {
                    redisClientService.set(entry.toString(),map.get(entry).toString());
                }
            }
        } catch (Exception ex) {
            LogUtils.getInstance(ChargeMonitorService.class).error(ex.getMessage());
        }
        //long b = System.currentTimeMillis();
        //System.out.println("总共耗时==" + (b - a));
        return ResponseEntity.success();
    }

    @Override
    public ResponseEntity queryStateMonitor(Object t) {
        List<String> devices = (List<String>) t;
        List<DeviceMonitorDto> deviceMonitorDtos = new ArrayList<>();
        for(String device :devices)
        {
            DeviceMonitorDto deviceMonitorDto = new DeviceMonitorDto();
            deviceMonitorDto.setDevice(device);
            String alarm = MyConstant.DEVICE_ALARM_MONITOR + device;
            String state = MyConstant.DEVICE_STATE_MONITOR + device;
            String oee = MyConstant.DEVICE_OEE_MONITOR + device;
            Object alarmJson = redisClientService.get(alarm);
            Object stateJson = redisClientService.get(state);
            Object oeeJson = redisClientService.get(oee);
            if(alarmJson != null)
                deviceMonitorDto.setAlarm(alarmJson.toString());
            else
                deviceMonitorDto.setAlarm("");
            if(stateJson != null)
                deviceMonitorDto.setState(Integer.parseInt(stateJson.toString()));
            else
                deviceMonitorDto.setState(1);
            if(oeeJson != null)
                deviceMonitorDto.setOee(oeeJson.toString());
            else
                 deviceMonitorDto.setOee("0");

            deviceMonitorDtos.add(deviceMonitorDto);
        }
        return ResponseEntity.success(deviceMonitorDtos);
    }
}
