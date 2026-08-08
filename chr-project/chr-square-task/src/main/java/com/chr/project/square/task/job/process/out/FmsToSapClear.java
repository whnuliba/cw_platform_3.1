package com.chr.project.square.task.job.process.out;

import com.chr.cache.RedisClientService;
import com.chr.project.square.fms.mapper.FmsSubmitWorkToSapMapper;
import com.chr.project.square.fms.service.FmsSubmitWorkToSapService;
import com.chr.project.square.task.job.process.finalList.FinalParam;
import com.chr.schedule.TaskJob;
import org.springframework.beans.factory.annotation.Autowired;

public class FmsToSapClear extends TaskJob {

    @Autowired
    public RedisClientService redisClientService;
    @Autowired
    public FmsSubmitWorkToSapService fmsSubmitWorkToSapService;


    @Override
    protected void execute(Object scheduleType, Object scheduleCode) {
        Object o = redisClientService.get(FinalParam.SYS_PARAMS_CLEAR_DATA_FMS_TO_SAP_CLEAR);
        /**判断当前参数是否为空，为空抛出异常*/
        if(o == null || o.toString().equals("")){
            throw new RuntimeException("当前系统参数为空！");
        }
        /**删除相关参数*/
        int day = 0 - Integer.parseInt(o.toString());
        String time = FinalParam.getDate(day);
        fmsSubmitWorkToSapService.deleteByCreateTime(time);
    }
}
