package com.chr.project.square.fms.dto;

import com.chr.project.square.fms.entity.ChargeResultDts;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
public class ChargeResultDto {
    private String lotNo;

    private String cellType;

    private String workNo;

    private String workShift;

    private Integer deviceState;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date inStation;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date outStation;

    private String cellBarCode;

    private String workPeople;

    private String deviceNo;

    private Integer cellState;

    private String processName;

    private Integer channelNo;

    private String boxCode;

    private String unit;
    @JsonSerialize(using= ToStringSerializer.class)
    private Long actId;
    @JsonSerialize(using= ToStringSerializer.class)
    private Long lineId;

    private String flowCode;

    private String pltCode;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date beginTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date endTime;

    private BigDecimal totalCapacity;

    private BigDecimal beginVoltage;

    private BigDecimal endVoltage;

    private String protectCode;

    private BigDecimal temperature;

    private String trayCode;

    private List<ChargeResultDts> resultData;

    private String flowVersion;

    private String errorCode;
    private String remark;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date bTime;//上线开始时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date eTime;//上线结束时间
}
