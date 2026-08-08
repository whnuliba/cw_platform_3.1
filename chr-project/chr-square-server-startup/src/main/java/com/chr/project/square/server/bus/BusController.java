package com.chr.project.square.server.bus;
import com.alibaba.fastjson.JSON;
import com.chr.base.BaseTicketDo;
import com.chr.common.ApplicationContextUtils;
import com.chr.common.ErrorCode;
import com.chr.common.StringUtil;
import com.chr.common.result.ResponseEntity;
import com.chr.common.result.ResponseStatus;
import com.chr.common.utils.AesUtils;
import com.chr.common.utils.LogUtils;
import com.chr.project.square.server.Device;
import com.chr.project.square.server.request.DeviceRequest;
import com.chr.project.square.server.service.BusService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * @author wanghao
 * @date 2021/6/28 11:21
 * VERSION 1.0
 */
@RestController
@RequestMapping("bus/api")
public class BusController {
  @Autowired
  private BusService busService;
  @PostMapping("result")
  public ResponseEntity createDeviceData(@RequestBody DeviceRequest<Object> data, @RequestHeader HttpHeaders headers, HttpServletRequest request){
    //检查头信息
    List<String> heds =headers.get("authorization");
    if(heds==null || heds.size()==0)
      return  ResponseEntity.error(ErrorCode.AUTH_FAILED);
    String token = heds.get(0);
    if(!token.startsWith("Bearer "))
      return  ResponseEntity.error(ErrorCode.AUTH_FAILED);
    token = token.substring(7);
    //String ticketStr =  AesUtils.decryptAES(token);
    String ticketStr =  AesUtils.decryptEcbMode(token,null);
    if(null == ticketStr)
      return ResponseEntity.error(ErrorCode.AUTH_FAILED);
    BaseTicketDo baseTicketDo  =JSON.parseObject(ticketStr, BaseTicketDo.class);
    if(!DeviceRequest.isRequest(data))
      return ResponseEntity.error(ErrorCode.DATA_ERROR);
    String resourceNo = data.getResourceNo();
    if(!StringUtil.isNoneEmpty(resourceNo))
       resourceNo=baseTicketDo.getBizCode();
    if(!StringUtil.isNoneEmpty(resourceNo))
       return ResponseEntity.error("资源号不能为空");
    resourceNo = resourceNo.toUpperCase();
    Device device = (Device) ApplicationContextUtils.getBean(resourceNo);
    String jsonData = JSON.toJSONString(data.getData());
    busService.recordLog(resourceNo,jsonData,request);
    //LogUtils.getInstance(this.getClass()).warn(jsonData);
    ResponseEntity<Object> responseEntity = device.parse(data.getData());
    if(responseEntity.getCode()== ResponseStatus.SUCCESS.getValue()){
      //记录需要上报MES的信息 写入到redis中
      busService.FmsToMesRecord(resourceNo,jsonData);
    }
    return responseEntity;
  }

}
