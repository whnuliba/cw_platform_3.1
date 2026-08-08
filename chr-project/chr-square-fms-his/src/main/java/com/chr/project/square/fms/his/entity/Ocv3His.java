package com.chr.project.square.fms.his.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import com.chr.base.BaseEntity;
import com.chr.project.square.fms.his.base.HisBaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * @author 
 * 
 */
@Data
public class Ocv3His extends HisBaseEntity implements Serializable {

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

    private String pltId;

    private String lineId;

    @JsonProperty("OCV")
    private BigDecimal OCV;
    @JsonProperty("IMP")
    private BigDecimal IMP;

    private String deviceNo;

    private String processName;

    private String trayCode;

    @JsonProperty("PPSV")
    private BigDecimal PPSV;
    @JsonProperty("NPCV")
    private BigDecimal NPCV;

    private String flowVersion;

    private String remark;

    private String errorCode;

    private static final long serialVersionUID = 1L;
}