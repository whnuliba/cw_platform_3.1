package com.chr.schedule.dto;

import lombok.Data;

/**
 * @Class ReportMetaDto
 * @author: wanghao
 * @Date:2022/3/7 14:35
 * @Version 1.0
 */
@Data
public class ReportMetaDto {
    private Integer dsType;

    private String dsUrl;

    private String dsUser;

    private String dsPwd;

    private String bizCode;

    private String bizName;

    private String bizDsc;

    private String dsDriver;

}
