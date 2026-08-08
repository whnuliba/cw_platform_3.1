package com.chr.schedule.ws.impl;
import com.alibaba.fastjson.JSON;
import com.chr.common.ErrorCode;
import com.chr.common.StringUtil;
import com.chr.common.result.ResponseEntity;
import com.chr.common.result.Result;
import com.chr.schedule.dto.BusRequest;
import com.chr.schedule.service.TaskEsbScriptsService;
import com.chr.schedule.ws.WsInterfaceService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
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
@WebService(serviceName="wsInterfaceService",targetNamespace="http://www.chr-group.net/",endpointInterface="com.chr.schedule.ws.WsInterfaceService")
public class WsInterfaceServiceImpl  implements WsInterfaceService {
    @Autowired
    private TaskEsbScriptsService taskEsbScriptsService;
    @Override
    public Object invoke(String requestData) {
        if(!StringUtil.isNoneEmpty(requestData))
             return ResponseEntity.error();
        ObjectMapper mapper = new ObjectMapper();
        try {
            JavaType javaType = mapper.getTypeFactory().constructParametricType(BusRequest.class,Object.class);
            BusRequest<Object> data = mapper.readValue(requestData,javaType);
            if(!BusRequest.isRequest(data))
                return ResponseEntity.error(ErrorCode.DATA_ERROR);
            String resourceNo = data.getResourceNo();

            if(!StringUtil.isNoneEmpty(resourceNo))
                return ResponseEntity.error("资源号不能为空");
            Result result =taskEsbScriptsService.busExec(resourceNo,data.getData());
            if(!result.isSuccess())
                return JSON.toJSONString(ResponseEntity.error(result.getMessage()));
            if(result.getData()!=null && (result.getData() instanceof String  || result.getData() instanceof Number  || result.getData() instanceof Boolean ))
              return result.getData();
            return mapper.writeValueAsString(result.getData());
        }catch (Exception ex){
            return JSON.toJSONString(ResponseEntity.error(ex.getMessage()));
        }
    }
}
