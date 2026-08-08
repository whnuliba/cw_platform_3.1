package com.chr.project.square.fms.entity;

import java.io.Serializable;
import java.util.Date;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

/**
 * @author 
 * 
 */
@Data
public class DailyEfficiencyStatistics implements Serializable {


    private Date myDateTime;
    @JsonSerialize(using= ToStringSerializer.class)
    private Long id;

    private String day;

    private Long lineNo;

    private Integer status;

    private String processCode;

    private Integer increase;

    private Integer onLineNum;

    private Integer cellState;

    private String deviceNo;

    private Integer retest;

    private Date statisticsTime;

    private static final long serialVersionUID = 1L;
}