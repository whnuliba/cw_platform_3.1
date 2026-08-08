package com.chr.schedule.controller;

import com.alibaba.fastjson.JSON;
import com.chr.base.BaseTicketDo;
import com.chr.common.ApplicationContextUtils;
import com.chr.common.Assert;
import com.chr.common.ErrorCode;
import com.chr.common.StringUtil;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.ResponseEntity;
import com.chr.common.result.Result;
import com.chr.common.utils.AesUtils;
import com.chr.common.utils.LogUtils;
import com.chr.schedule.dto.BusRequest;
import com.chr.schedule.service.TaskEsbScriptsService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;

/**
 * @author wanghao
 * @date 2021/6/28 11:21
 * VERSION 1.0
 */
@RestController
@RequestMapping("esb/api")
public class BusController {
  @Autowired
  private TaskEsbScriptsService taskEsbScriptsService;
  @PostMapping("result")
  public Object createDeviceData(@RequestBody BusRequest<Object> data, @RequestHeader HttpHeaders headers, HttpServletRequest request, HttpServletResponse response){
    //检查头信息
    long a = System.currentTimeMillis();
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
    if(!BusRequest.isRequest(data))
      return ResponseEntity.error(ErrorCode.DATA_ERROR);
    String resourceNo = data.getResourceNo();
    if(!StringUtil.isNoneEmpty(resourceNo))
       resourceNo=baseTicketDo.getBizCode();
    if(!StringUtil.isNoneEmpty(resourceNo))
       return ResponseEntity.error("资源号不能为空");
    Result result = taskEsbScriptsService.busExec(resourceNo,data.getData(),request,response);
    long b = System.currentTimeMillis();
    System.out.println("耗时"+resourceNo+":=>"+(b-a));
    LogUtils.getInstance(this.getClass()).info("耗时"+resourceNo+":=>"+(b-a));
    if(!result.isSuccess())
      return ResponseEntity.error(result.getMessage());
    return result.getData();
  }

  @PostMapping("invoke")
  public Object pageInvoke(@RequestBody BusRequest<Object> data, @RequestHeader HttpHeaders headers, HttpServletRequest request, HttpServletResponse response){
    //检查头信息
    if(data==null)
      throw new BussinessException("参数不能为空");
    String resourceNo = data.getResourceNo();
    Assert.notEmpty(resourceNo,"参数不能为空");
    if(!StringUtil.isNoneEmpty(resourceNo))
      return ResponseEntity.error("资源号不能为空");
    Result result = taskEsbScriptsService.busExec(resourceNo,data.getData(),request,response);
    if(!result.isSuccess())
      return ResponseEntity.error(result.getMessage());
    return result.getData();
  }
}
