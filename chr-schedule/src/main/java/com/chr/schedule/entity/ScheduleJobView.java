package com.chr.schedule.entity;

import java.io.Serializable;
import java.util.Date;

import com.chr.base.BaseEntity;
import lombok.Data;

/**
 * @author
 * VIEW
 */
@Data
public class ScheduleJobView  extends BaseEntity implements Serializable {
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

    private String businessCode;

    private static final long serialVersionUID = 1L;
}
