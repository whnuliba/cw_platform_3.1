package com.chr.schedule.entity;

import java.io.Serializable;
import com.chr.base.BaseEntity;
import lombok.Data;

/**
 * @author
 *
 */
@Data
public class ScheduleJob extends BaseEntity implements Serializable {
    private String scheduleCode;

    private String scheduleName;

    private String scheduleGrpCode;

    private String cron;

    private String jobClass;

    private String scheduleType;

    private String triggerState;

    private Long nextFireTime;

    private Long preFireTime;

    private Long startTime;

    private Long endTime;

    private String nextFireTimeStr;

    private String preFireTimeStr;

    private String startTimeStr;

    private String endTimeStr;

    private String businessCode;

    private static final long serialVersionUID = 1L;

//    public ScheduleJob() {
//
//    }

//    public ScheduleJob(String scheduleCode, String scheduleName, String scheduleGrpCode, String cron, String jobClass, String scheduleType) {
//        this.scheduleCode = scheduleCode;
//        this.scheduleName = scheduleName;
//        this.scheduleGrpCode = scheduleGrpCode;
//        this.cron = cron;
//        this.jobClass = jobClass;
//        this.scheduleType = scheduleType;
//    }

}
