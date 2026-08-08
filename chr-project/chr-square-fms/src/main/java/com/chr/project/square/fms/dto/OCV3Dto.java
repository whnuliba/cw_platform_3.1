package com.chr.project.square.fms.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
@Data
public class OCV3Dto {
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

    private String deviceCode;

    private Integer cellState;

    private Integer channelNo;
    @JsonSerialize(using= ToStringSerializer.class)
    private Long pltId;
    @JsonSerialize(using= ToStringSerializer.class)
    private Long lineId;

    private BigDecimal OCV;

    private BigDecimal IMP;

    private String deviceNo;

    private String processName;

    private BigDecimal PPSV;

    private BigDecimal NPCV;

    private  String trayCode;

    private String flowVersion;

    private String remark;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date bTime;//上线开始时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date eTime;//上线结束时间

    private String errorCode;
    /**是否复测*/
    private Integer retest;
}
