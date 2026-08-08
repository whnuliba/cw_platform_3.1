package com.chr.schedule.service.impl;

import com.chr.base.BaseServiceImpl;
import com.chr.common.ErrorCode;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.Page;
import com.chr.multds.dynamic.DataSource;
import com.chr.schedule.entity.ScheduleJob;
import com.chr.schedule.mapper.ScheduleJobMapper;
import com.chr.schedule.service.ScheduleService;
import org.quartz.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.text.MessageFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@Service

public class ScheduleServiceImpl extends BaseServiceImpl<ScheduleJobMapper, ScheduleJob> implements ScheduleService {
    @Autowired
    private ScheduleJobMapper scheduleJobMapper;
    private static final Logger logger = LoggerFactory.getLogger(ScheduleServiceImpl.class);
    @Autowired
    private Scheduler scheduler;
    @Override
    
    public  Date start(String id) {
        ScheduleJob  scheduleJob = scheduleJobMapper.selectByPrimaryKey(id);
        if(scheduleJob==null)
            throw new BussinessException(ErrorCode.PARAMETER_NULL);
        //Scheduler scheduler = schedulerBean.getScheduler();
        String grpName =Scheduler.DEFAULT_GROUP;
        if(StringUtils.hasText(scheduleJob.getScheduleGrpCode()))
            grpName=scheduleJob.getScheduleGrpCode();
        if(!StringUtils.hasText(scheduleJob.getJobClass())) {
            logger.info("taskNo={},taskName={},scheduleRule={} load to quartz success!", scheduleJob.getScheduleCode(), scheduleJob.getScheduleName(), scheduleJob.getCron());
            return null;
        }
        Class clazz = null;
        try {
            clazz = Class.forName(scheduleJob.getJobClass());
        } catch (ClassNotFoundException e) {
            logger.error("taskNo={},taskName={},scheduleRule={} load to quartz success!", scheduleJob.getScheduleCode(), scheduleJob.getScheduleName(), scheduleJob.getCron());
            return null;
        }

        TriggerKey triggerKey = TriggerKey.triggerKey(scheduleJob.getScheduleCode(), grpName);
        JobDetail jobDetail = JobBuilder.newJob(clazz)
                .withDescription(scheduleJob.getScheduleName())
                .withIdentity(scheduleJob.getScheduleCode(), grpName).build();
        JobDataMap jobDataMap = jobDetail.getJobDataMap();
        jobDataMap.put("ScheduleCode", scheduleJob.getScheduleCode());
        jobDataMap.put("ScheduleType", scheduleJob.getScheduleType());
        jobDataMap.put("ScheduleGrpCode", scheduleJob.getScheduleGrpCode());
        jobDataMap.put("BusinessCode", scheduleJob.getBusinessCode());
        jobDataMap.put("task",scheduleJob);
        CronScheduleBuilder cronScheduleBuilder = CronScheduleBuilder.cronSchedule(scheduleJob.getCron());
        CronTrigger cronTrigger = TriggerBuilder.newTrigger()
                .withDescription(scheduleJob.getScheduleName())
                .withIdentity(triggerKey)
                .withSchedule(cronScheduleBuilder)
                .build();

        try {
            //判断JOB是否已经存在
            //**STATE_BLOCKED 4 阻塞
            //STATE_COMPLETE 2 完成
            //STATE_ERROR 3 错误
            //STATE_NONE -1 不存在
            //STATE_NORMAL 0 正常
            //STATE_PAUSED 1 暂停**
            /* WAITING:等待   PAUSED:暂停  ACQUIRED:正常执行  BLOCKED：阻塞  ERROR：错误 */
            Trigger.TriggerState state = scheduler.getTriggerState(triggerKey);
            JobKey jobKey = JobKey.jobKey(scheduleJob.getScheduleCode(), grpName);
            Date d = new Date();
            if(!scheduler.checkExists(jobKey)){
                 d = scheduler.scheduleJob(jobDetail, cronTrigger);
            }
            if(scheduler.isShutdown()){
                scheduler.start();
            }
            logger.info("taskNo={},taskName={},scheduleRule={} load to quartz success!", scheduleJob.getScheduleCode(), scheduleJob.getScheduleName(), scheduleJob.getCron());
            return d;
        } catch (SchedulerException e) {
            logger.error("taskNo={},taskName={},scheduleRule={} load to quartz fail! desc:{}",
                    scheduleJob.getScheduleCode(),
                    scheduleJob.getScheduleName(),
                    scheduleJob.getCron(),e.getMessage());
        }
        return null;
    }
    /**
     * 恢复任务
     */
    @Override
    
    public  void resumeJob(String id) {
        ScheduleJob  scheduleJob = scheduleJobMapper.selectByPrimaryKey(id);
        if(scheduleJob==null)
            throw new BussinessException(ErrorCode.PARAMETER_NULL);
        String grpName =Scheduler.DEFAULT_GROUP;
        if(StringUtils.hasText(scheduleJob.getScheduleGrpCode()))
            grpName=scheduleJob.getScheduleGrpCode();
        TriggerKey triggerKey = TriggerKey.triggerKey(scheduleJob.getScheduleCode(), grpName);
        JobKey jobKey = JobKey.jobKey(scheduleJob.getScheduleCode(), grpName);
        try {
            scheduler.resumeTrigger(triggerKey);
            scheduler.resumeJob(jobKey);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("任务恢复失败", e);
        }
    }
    /**
     * 暂停任务
     */
    @Override
    
    public void pauseJob(String id) {
        ScheduleJob  scheduleJob = scheduleJobMapper.selectByPrimaryKey(id);
        if(scheduleJob==null)
            throw new BussinessException(ErrorCode.PARAMETER_NULL);
       // Scheduler scheduler = schedulerBean.getScheduler();
        String grpName =Scheduler.DEFAULT_GROUP;
        if(StringUtils.hasText(scheduleJob.getScheduleGrpCode()))
            grpName=scheduleJob.getScheduleGrpCode();
        JobKey jobKey = JobKey.jobKey(scheduleJob.getScheduleCode(), grpName);
        TriggerKey triggerKey = TriggerKey.triggerKey(scheduleJob.getScheduleCode(), grpName);
        try {
            scheduler.pauseTrigger(triggerKey);
             scheduler.pauseJob(jobKey);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("任务恢复失败", e);
        }
    }
    /**
     * 删除任务
     */
    @Override
    
    @Transactional(rollbackFor = Exception.class)
    public  boolean deleteJob(String id) {
        ScheduleJob  scheduleJob = scheduleJobMapper.selectByPrimaryKey(id);
        if(scheduleJob==null)
            throw new BussinessException(ErrorCode.PARAMETER_NULL);
        String grpName =Scheduler.DEFAULT_GROUP;
        if(StringUtils.hasText(scheduleJob.getScheduleGrpCode()))
            grpName=scheduleJob.getScheduleGrpCode();
        JobKey jobKey = JobKey.jobKey(scheduleJob.getScheduleCode(), grpName);
        try {
            scheduler.unscheduleJob(TriggerKey.triggerKey(scheduleJob.getScheduleCode(), grpName));
            boolean f = scheduler.deleteJob(jobKey);
            int i = scheduleJobMapper.deleteByPrimaryKey(id);
            if(i<=0)
                throw new BussinessException(ErrorCode.DATA_UPDATE_FAIR);
            return f;
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("任务删除失败", e);
        }
    }



    @Override
    public boolean stop(String id) {
          return remove(id);
    }

    @Override
    public Date restart(String id) {
       if(remove(id))
           return start(id);
       return null;
       }

    @Override
    
    public boolean remove(String id) {
        ScheduleJob  scheduleJob = scheduleJobMapper.selectByPrimaryKey(id);
        if(scheduleJob==null)
            throw new BussinessException(ErrorCode.PARAMETER_NULL);
        String grpName =Scheduler.DEFAULT_GROUP;
        if(StringUtils.hasText(scheduleJob.getScheduleGrpCode()))
            grpName=scheduleJob.getScheduleGrpCode();
        try {
            TriggerKey triggerKey = new TriggerKey(scheduleJob.getScheduleCode(), grpName);
            scheduler.pauseTrigger(triggerKey);// 停止触发器
            scheduler.unscheduleJob(triggerKey);// 移除触发器
            JobKey jobKey = new JobKey(scheduleJob.getScheduleCode(), grpName);
            boolean b = scheduler.deleteJob(jobKey);// 删除任务
            logger.info("taskNo={},taskName={},scheduleRule={} remove to quartz success!",
                    scheduleJob.getScheduleCode(),
                    scheduleJob.getScheduleName(),
                    scheduleJob.getCron());
            return b;

        } catch (SchedulerException e) {
            logger.error("jobCode={},jobName={},Cron={} load to quartz fail! desc:{}",
                    scheduleJob.getScheduleCode(),
                    scheduleJob.getScheduleName(),
                    scheduleJob.getCron(),e.getMessage());
            return false;
        }
    }

    @Override
    protected ScheduleJobMapper mapper() {
        return scheduleJobMapper;
    }

    @Override
    protected ScheduleJob defaultModel() {
        return new ScheduleJob();
    }
    @Override
    
    public int createJob(ScheduleJob scheduleJob) {
        if(StringUtils.hasText(scheduleJob.getId()))
            super.save(scheduleJob);
        ScheduleJob job =  scheduleJobMapper.selectByGrpAndCode(scheduleJob.getScheduleCode(),scheduleJob.getScheduleGrpCode());
        if(job!=null)
            throw new BussinessException(ErrorCode.TASK_SCHEDULE_ISEXITS.code(), MessageFormat.format("组号【{0}】，任务编码【{1}】已经存在",scheduleJob.getScheduleGrpCode(),scheduleJob.getScheduleCode()));
       return super.save(scheduleJob);
    }

    @Override
    
    public Page<ScheduleJob> getPages(Page<ScheduleJob> page) {
        Page<ScheduleJob> pages =  super.getPages(page);
        List<ScheduleJob> lst = pages.getData();
        //DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd hh:mm:ss");
        lst.forEach(c->{
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
            if(c.getPreFireTime()!=null && c.getPreFireTime()!=0 ){
                Date preFireTime = new Date(c.getPreFireTime());
                c.setPreFireTimeStr(dateFormat.format(preFireTime));
            }
            if(c.getEndTime()!=null  && c.getEndTime()!=0 ){
                Date endTime = new Date(c.getEndTime());
                c.setEndTimeStr(dateFormat.format(endTime));
            }
            if(c.getStartTime()!=null  && c.getStartTime()!=0 ){
                Date startTime = new Date(c.getStartTime());
                c.setStartTimeStr(dateFormat.format(startTime));
            }
            if(c.getNextFireTime()!=null  && c.getNextFireTime()!=0 ){
                Date nextFireTime = new Date(c.getNextFireTime());
                c.setNextFireTimeStr(dateFormat.format(nextFireTime));
            }
        });
        return pages;
    }

    @Override
    
    public int updateCronAndJobClass(ScheduleJob scheduleJob) {
        remove(scheduleJob.getId());
        return scheduleJobMapper.updateByPrimaryKeySelective(scheduleJob);
    }
}
