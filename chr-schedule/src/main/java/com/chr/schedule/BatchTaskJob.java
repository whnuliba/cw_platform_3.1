package com.chr.schedule;

import com.chr.common.utils.LogUtils;
import org.quartz.DisallowConcurrentExecution;
import org.quartz.Job;
import org.quartz.JobDataMap;
import org.quartz.JobExecutionContext;

/**
 * @Class BatchTaskJob
 * @author: wanghao
 * @Date:2022/9/27 16:35
 * @Version 1.0
 */
@DisallowConcurrentExecution
public abstract class BatchTaskJob implements Job {
    @Override
    public void execute(JobExecutionContext jobExecutionContext) {
        //SpringBeanAutowiringSupport.processInjectionBasedOnCurrentContext(this);
        try{
            JobDataMap jobDataMap = jobExecutionContext.getMergedJobDataMap();
            Object scheduleType = jobDataMap.get("ScheduleType");
            Object scheduleCode = jobDataMap.get("ScheduleCode");
            Object scheduleGrpCode = jobDataMap.get("ScheduleGrpCode");
            Object businessCode = jobDataMap.get("BusinessCode");
            execute(businessCode,scheduleType,scheduleCode,scheduleGrpCode);
        }catch (Exception ex){
            LogUtils.getInstance(this.getClass()).error(ex.getMessage());
            return;
        }
    }
    protected abstract void execute(Object businessCode,Object scheduleType,Object scheduleCode,Object scheduleGrpCode);
}
