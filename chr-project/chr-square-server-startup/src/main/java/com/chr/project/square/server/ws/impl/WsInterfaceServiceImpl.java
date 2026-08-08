package com.chr.project.square.server.ws.impl;

import com.alibaba.fastjson.JSON;
import com.chr.common.ApplicationContextUtils;
import com.chr.common.ErrorCode;
import com.chr.common.Request;
import com.chr.common.StringUtil;
import com.chr.common.result.ResponseEntity;
import com.chr.project.square.server.Device;
import com.chr.project.square.server.request.DeviceRequest;
import com.chr.project.square.server.service.BusService;
import com.chr.project.square.server.ws.WsInterfaceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.jws.WebService;

/**
 * ClassName WsInterfaceService
 * Description
 * Create by 王浩
 * Date 2021/9/16 13:22
 */
@Component("wsInterfaceService")
@WebService(serviceName="wsInterfaceService",targetNamespace="http://www.chr-group.net/",endpointInterface="com.chr.project.square.server.ws.WsInterfaceService")
public class WsInterfaceServiceImpl  implements WsInterfaceService {
    @Autowired
    private BusService busService;
    @Override
    public ResponseEntity invoke(String requestData) {
        if(!StringUtil.isNoneEmpty(requestData))
             return ResponseEntity.error();
        DeviceRequest<Object> request = JSON.parseObject(requestData,DeviceRequest.class);
        String resourceNo = request.getResourceNo();
        if(!StringUtil.isNoneEmpty(resourceNo))
            return ResponseEntity.error(ErrorCode.ERROR);
        resourceNo = resourceNo.toUpperCase();
        Device device = (Device) ApplicationContextUtils.getBean(resourceNo);
        String jsonData = JSON.toJSONString(request);
        busService.recordLog(resourceNo,jsonData,"");
        return device.parse(request.getData());
    }
}
