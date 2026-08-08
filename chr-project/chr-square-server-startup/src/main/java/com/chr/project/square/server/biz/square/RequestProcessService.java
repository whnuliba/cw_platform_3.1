package com.chr.project.square.server.biz.square;

import com.alibaba.fastjson.JSON;
import com.chr.cache.RedisClientService;
import com.chr.common.Constant;
import com.chr.common.StringUtil;
import com.chr.common.result.ResponseEntity;
import com.chr.common.result.Result;
import com.chr.project.square.fms.dto.RequestProcessDto;
import com.chr.project.square.fms.service.ProcessFlowService;
import com.chr.project.square.server.AbstractDeviceParse;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * ClassName RequestProcessService
 * Description
 * Create by 王浩
 * Date 2021/9/1 8:41
 * 用来查询ocv,dcir,化成分容的工艺参数
 */
public class RequestProcessService extends AbstractDeviceParse<RequestProcessDto> {
    @Autowired
    private ProcessFlowService processFlowService;
    private final static String COMMON_CELL_TYPE_DEVICE="COMMON_CELL_TYPE_DEVICE_";
    @Autowired
    private RedisClientService redisClientService;

    @Override
    protected ResponseEntity<Object> execute(RequestProcessDto device) {

        if(device==null){
           return ResponseEntity.error("请求参数为空");
        }
        if(!StringUtil.isNoneEmpty(device.getProcessCode())){
            return ResponseEntity.error("工艺参数为空");
        }
        if(!StringUtil.isNoneEmpty(device.getFlowCode()) && StringUtil.isNoneEmpty(device.getCellType())){
            String key = Constant.SYS_PARAMS_PREFIX+COMMON_CELL_TYPE_DEVICE+device.getCellType();
            Object productName =  redisClientService.get(key);
            String cellType = productName==null?"":productName.toString();
            device.setCellType(cellType);
        }
        Result<String> result = processFlowService.findProcessContentByFlow(device);
        if(result.isSuccess()){
             Map<String,Object> processObj =  JSON.parseObject(result.getData(), LinkedHashMap.class);
            return ResponseEntity.success(processObj,ResponseEntity.DataType.JSON);
        }
        return ResponseEntity.error("查找参数不存在或异常");
    }
}
