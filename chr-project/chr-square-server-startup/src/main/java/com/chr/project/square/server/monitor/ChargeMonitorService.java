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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * ClassName ChargeMonitorService
 * Description
 * Create by 王浩
 * Date 2021/9/14 19:27
 */
@Service("chargeMonitorService")
public class ChargeMonitorService implements MonitorService {
    private static long DEFAULT_EXPIRE = 60;
    @Autowired
    private RedisClientService redisClientService;

    @Override
    public ResponseEntity getDataMonitor(String rackCode) {
        String key = MyConstant.CACHE_DATA_CHARGE_MONITOR + rackCode;
        JSONObject parse = new JSONObject();
        Object json = redisClientService.get(key);
        if(json != null){
             parse = (JSONObject) JSONObject.parse(json.toString());
        }
        return ResponseEntity.success(parse);
    }

    //是否走websocket
    @Override
    public ResponseEntity createDataMonitor(Object o) {
        //long a = System.currentTimeMillis();
        try {
            List<ChargeMonitorDto.DataMonitor> chargeMonitorDtos = (List<ChargeMonitorDto.DataMonitor>) o;

            for (ChargeMonitorDto.DataMonitor chargeMonitorDto : chargeMonitorDtos
            ) {
                if (!StringUtil.isNoneEmpty(chargeMonitorDto.getBox()))
                    return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
                String key = MyConstant.CACHE_DATA_CHARGE_MONITOR + chargeMonitorDto.getBox();
                String json = JSON.toJSONString(chargeMonitorDto);
                redisClientService.set(key, json, DEFAULT_EXPIRE);
            }
        } catch (Exception ex) {
            LogUtils.getInstance(ChargeMonitorService.class).error(ex.getMessage());
        }
        //long b = System.currentTimeMillis();
        //System.out.println("总共耗时==" + (b - a));
        return ResponseEntity.success();
    }

    @Override
    public ResponseEntity createStateMonitor(Object t) {
        try {
            List<ChargeMonitorDto.StateMonitor> stateMonitors = (List<ChargeMonitorDto.StateMonitor>) t;
            for (ChargeMonitorDto.StateMonitor stateMonitorDto : stateMonitors
            ) {
                if (!StringUtil.isNoneEmpty(stateMonitorDto.getBox()))
                    return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
                if (!StringUtil.isNoneEmpty(stateMonitorDto.getBox()))
                    return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
                String key = MyConstant.CACHE_STATE_CHARGE_MONITOR + stateMonitorDto.getBox();
                String json = JSON.toJSONString(stateMonitorDto);
                redisClientService.set(key, json, DEFAULT_EXPIRE);
            }
        } catch (Exception ex) {
            LogUtils.getInstance(ChargeMonitorService.class).error(ex.getMessage());
        }
        return ResponseEntity.success();
    }

    @Override
    public ResponseEntity queryStateMonitor(Object t) {
        List<String> list = (List<String>) t;
        List<ChargeMonitorDto.QueryStateMonitor> queryStateMonitors = new ArrayList<>();

            for (String rackCode: list) {
                try {
                    String key = MyConstant.CACHE_STATE_CHARGE_MONITOR + rackCode;
                    Object json = redisClientService.get(key);
                    if (json != null) {
                        ChargeMonitorDto.QueryStateMonitor queryStateMonitor = JSON.parseObject(json.toString(), ChargeMonitorDto.QueryStateMonitor.class);
                        queryStateMonitor.setSuccess(true);
                        queryStateMonitors.add(queryStateMonitor);
                    }else{
                        ChargeMonitorDto.QueryStateMonitor queryStateMonitor = new ChargeMonitorDto.QueryStateMonitor();
                        queryStateMonitor.setSuccess(false);
                        queryStateMonitor.setBox(rackCode);
                        queryStateMonitors.add(queryStateMonitor);
                    }
                } catch (Exception ex) {
                    ChargeMonitorDto.QueryStateMonitor queryStateMonitor = new ChargeMonitorDto.QueryStateMonitor();
                    queryStateMonitor.setSuccess(false);
                    queryStateMonitor.setBox(rackCode);
                    queryStateMonitors.add(queryStateMonitor);
                }
            }
            return ResponseEntity.success(queryStateMonitors);

    }

}
