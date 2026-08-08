package com.chr.schedule;

import com.chr.common.utils.LogUtils;
import org.quartz.DisallowConcurrentExecution;
import org.quartz.Job;
import org.quartz.JobDataMap;
import org.quartz.JobExecutionContext;

/**
 * @author wanghao
 * @date 2021/6/13 17:27
 * VERSION 1.0
 */
@DisallowConcurrentExecution
public abstract class TaskJob implements Job {
    @Override
    public void execute(JobExecutionContext jobExecutionContext) {
        //SpringBeanAutowiringSupport.processInjectionBasedOnCurrentContext(this);
        try{
            JobDataMap jobDataMap = jobExecutionContext.getMergedJobDataMap();
            Object scheduleType = jobDataMap.get("ScheduleType");
            Object scheduleCode = jobDataMap.get("ScheduleCode");
            execute(scheduleType,scheduleCode);
        }catch (Exception ex){
            LogUtils.getInstance(this.getClass()).error(ex.getMessage());
            return;
        }
    }
    protected abstract void execute(Object scheduleType,Object scheduleCode);
}
