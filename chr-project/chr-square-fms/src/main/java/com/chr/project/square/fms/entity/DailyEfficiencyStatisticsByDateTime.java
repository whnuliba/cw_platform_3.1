package com.chr.project.square.fms.entity;

import java.io.Serializable;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

/**
 * @author 
 * VIEW
 */
@Data
public class DailyEfficiencyStatisticsByDateTime implements Serializable {
    private Date dateTime;

    private Long id;
    @JsonSerialize(using= ToStringSerializer.class)
    private String lineId;

    private String lineNo;

    private String lineName;

    private Integer okIncrease;

    private Integer NGIncrease;

    private String processCode;

    private String processName;

    private String deviceNo;

    private Integer okReIncrease;

    private Integer NGReIncrease;

    private Long reIncrease;

    private Integer AllIncrease;

    private String RejectRatio;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date bTime;//上线开始时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date eTime;//上线结束时间

    private String tableName;

    /**NgParam*/
    private String Remark;

    private String CellState;

    private String NgName;

    private String Total;

    private Integer isRetest;

    private static final long serialVersionUID = 1L;
}