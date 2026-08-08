package com.chr.project.square.fms.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

@Data
public class DailyEfficiencyStatisticsDto {

    private String deviceNo;
    private String lineNo;
    @JsonFormat(pattern = "yyyy-MM-dd",timezone = "GMT+8")
    private Date bTime;//上线开始时间
    @JsonFormat(pattern = "yyyy-MM-dd",timezone = "GMT+8")
    private Date eTime;//上线结束时间
}
