package com.chr.project.square.fms.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import com.chr.base.BaseLongEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;
import com.chr.base.BaseEntity;

/**
 * @author 
 * 
 */
@Data
public class OCV3 extends BaseLongEntity implements Serializable {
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

    @JsonProperty("OCV")
    private BigDecimal OCV;
    @JsonProperty("IMP")
    private BigDecimal IMP;

    private String deviceNo;

    private String processName;
    @JsonProperty("PPSV")
    private BigDecimal PPSV;
    @JsonProperty("NPCV")
    private BigDecimal NPCV;

    private  String trayCode;

    private String flowVersion;

    private String remark;

    private String errorCode;
    /**是否复测*/
    private Integer retest;
    private static final long serialVersionUID = 1L;
}