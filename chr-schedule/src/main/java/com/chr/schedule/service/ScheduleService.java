package com.chr.schedule.service;

import com.chr.base.BaseService;
import com.chr.common.result.Page;
import com.chr.schedule.entity.ScheduleJob;
import org.quartz.Scheduler;

import java.util.Date;
import java.util.List;

public interface ScheduleService extends BaseService<ScheduleJob> {
    /**
     * 启动任务
     * @param scheduleJob
     * @return
     */
    public Date start(String id);
    boolean stop(String id);
    Date restart(String id);
    boolean remove(String id);
    /**
     * 暂停任务
     * scheduleJob
     */
    public  void pauseJob(String id);
    /**
     * 恢复任务
     * scheduleJob
     */
    public  void resumeJob(String id);
    public  boolean deleteJob(String id);

    /**
     * 创建任务
     * @param scheduleJob
     */
    int createJob(ScheduleJob scheduleJob);

    Page<ScheduleJob> getPages(Page<ScheduleJob> page);
    int updateCronAndJobClass(ScheduleJob scheduleJob);
}
