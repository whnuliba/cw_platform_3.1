package com.chr.project.square.server.ws;

import com.chr.common.Request;
import com.chr.common.result.ResponseEntity;

import javax.jws.WebMethod;
import javax.jws.WebResult;
import javax.jws.WebService;

/**
 * ClassName WsInterfaceService
 * Description
 * Create by 王浩
 * Date 2021/9/16 13:22
 */
@WebService(name="wsInterfaceService",targetNamespace="http://www.chr-group.net/")
public interface WsInterfaceService {
    @WebMethod
    @WebResult
    ResponseEntity invoke(String requestData);
}
