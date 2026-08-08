package com.chr.project.square.server.bus;
import com.chr.common.ApplicationContextUtils;
import com.chr.common.ErrorCode;
import com.chr.common.Request;
import com.chr.common.result.ResponseEntity;
import com.chr.project.square.server.dto.ChargeMonitorDto;
import com.chr.project.square.server.monitor.MonitorService;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author wanghao
 * @date 2021/6/28 11:21
 * VERSION 1.0
 */
@RestController
@RequestMapping("bus/monitor")
public class MonitorBusController {
  @PostMapping("charge/data")
  public ResponseEntity createDataMonitor(@RequestBody Request<List<ChargeMonitorDto.DataMonitor>> data, @RequestHeader HttpHeaders headers){
    if(!Request.isRequest(data))
      return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
    MonitorService monitorService = (MonitorService) ApplicationContextUtils.getBean("chargeMonitorService");
    return monitorService.createDataMonitor(data.getData());
  }

  @PostMapping("charge/query/data")
  public ResponseEntity getDataMonitor(@RequestBody Request<String> data){
    if(!Request.isRequest(data))
      return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
    MonitorService monitorService = (MonitorService) ApplicationContextUtils.getBean("chargeMonitorService");
    return monitorService.getDataMonitor(data.getData());
  }

  @PostMapping("charge/state")
  public ResponseEntity createStateMonitor(@RequestBody Request<List<ChargeMonitorDto.StateMonitor>> data, @RequestHeader HttpHeaders headers){
    if(!Request.isRequest(data))
      return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
    MonitorService monitorService = (MonitorService) ApplicationContextUtils.getBean("chargeMonitorService");
    return monitorService.createStateMonitor(data.getData());
  }
  @PostMapping("charge/query/state")
  public ResponseEntity queryStateMonitor(@RequestBody Request<List<String>> data, @RequestHeader HttpHeaders headers){
    if(!Request.isRequest(data))
      return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
    MonitorService monitorService = (MonitorService) ApplicationContextUtils.getBean("chargeMonitorService");
    return monitorService.queryStateMonitor(data.getData());
  }

  @PostMapping("deviceState/query/state")
  public ResponseEntity queryDeviceStateMonitor(@RequestBody Request<List<String>> data){
    if(!Request.isRequest(data))
      return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
    MonitorService monitorService = (MonitorService) ApplicationContextUtils.getBean("deviceMonitorService");
    return monitorService.queryStateMonitor(data.getData());
  }
  @PostMapping("deviceState/state")
  public ResponseEntity createDeviceStateMonitor(@RequestBody Request<List<String>> data){
    if(!Request.isRequest(data))
      return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
    MonitorService monitorService = (MonitorService) ApplicationContextUtils.getBean("deviceMonitorService");
    return monitorService.createStateMonitor(data.getData());
  }
}
