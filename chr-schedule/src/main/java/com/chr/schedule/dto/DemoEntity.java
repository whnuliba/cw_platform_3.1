package com.chr.schedule.dto;

import lombok.Data;

/**
 * @Class DemoEntity
 * @author: wanghao
 * @Date:2022/9/27 11:08
 * @Version 1.0
 */
@Data
public class DemoEntity {
    private String scheduleCode;

    private String scheduleName;

    private String schedulename;

    private String scheduleGrpCode;

    private String cron;

    private String jobClass;
}
