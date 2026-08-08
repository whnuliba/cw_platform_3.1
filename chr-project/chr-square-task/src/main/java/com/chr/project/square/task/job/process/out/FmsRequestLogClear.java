package com.chr.project.square.task.job.process.out;

import com.chr.cache.RedisClientService;
import com.chr.common.utils.LogUtils;
import com.chr.project.square.fms.MyConstant;
import com.chr.project.square.fms.mapper.FmsToMesInterMapper;
import com.chr.project.square.fms.mapper.InterfaceLogMapper;
import com.chr.project.square.fms.service.FmsToMesInterService;
import com.chr.project.square.fms.service.InterfaceLogService;
import com.chr.project.square.task.job.process.finalList.FinalParam;
import com.chr.schedule.TaskJob;
import org.springframework.beans.factory.annotation.Autowired;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.logging.Logger;

public class FmsRequestLogClear extends TaskJob {

    @Autowired
    public RedisClientService redisClientService;
    @Autowired
    public InterfaceLogService interfaceLogService;


    @Override
    protected void execute(Object scheduleType, Object scheduleCode) {
        /**获取系统参数内容*/
        Object o = redisClientService.get(FinalParam.SYS_PARAMS_CLEAR_DATA_FMS_REQUEST_LOG_CLEAR);
        /**判断当前参数是否为空，为空抛出异常*/
        if(o == null || o.toString().equals("")){
            throw new RuntimeException("当前系统参数为空！");
        }
        /**删除相关参数*/
        int day = 0 - Integer.parseInt(o.toString());
        String time = FinalParam.getDate(day);
        try {
            int delete = interfaceLogService.deleteByCreateTime(time);
        }catch (Exception e){
            e.printStackTrace();
        }
    }
}
