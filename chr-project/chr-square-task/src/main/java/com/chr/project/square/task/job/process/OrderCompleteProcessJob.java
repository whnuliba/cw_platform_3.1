package com.chr.project.square.task.job.process;

import com.chr.common.result.Result;
import com.chr.project.square.fms.MyConstant;
import com.chr.project.square.fms.entity.OrderInfo;
import com.chr.project.square.fms.service.OrderInfoService;
import com.chr.schedule.TaskJob;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

public class OrderCompleteProcessJob  extends TaskJob {
    @Autowired
    private OrderInfoService orderInfoService;
    @Override
    protected void execute(Object scheduleType, Object scheduleCode) {
        List<OrderInfo> list =orderInfoService.queryAlreadyCompleteByCurrTime(new Date(), MyConstant.OrderStates.RUNNING.getValue());
        if(list==null || list.size()==0)
            return;
        List<Long> ids = list.stream().map(c->c.getId()).collect(Collectors.toList());
         orderInfoService.batchUpdateStatus(ids,MyConstant.OrderStates.COMPLETE.getValue(), MyConstant.OrderStates.RUNNING.getValue());

    }
}
