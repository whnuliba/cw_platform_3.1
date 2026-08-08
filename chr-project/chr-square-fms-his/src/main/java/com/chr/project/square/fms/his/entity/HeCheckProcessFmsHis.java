package com.chr.project.square.fms.his.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import com.alibaba.fastjson.annotation.JSONField;
import com.chr.project.square.fms.his.base.HisBaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

/**
 * @author 
 * VIEW
 */
@Data
public class HeCheckProcessFmsHis extends HisBaseEntity implements Serializable {

    private String lotNo;

    private String cellType;

    private String workNo;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @JSONField(format= "yyyy-MM-dd HH:mm:ss")
    private Date inStation;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @JSONField(format= "yyyy-MM-dd HH:mm:ss")
    private Date outStation;

    private String cellBarCode;

    private Float vacuumRate;

    private Float vacuumTime;

    private String cavityInfo;

    private String processName;

    private String vacuumPressure;

    private Integer cellState;

    private String workPeople;

    private String deviceNo;

    private String bnNo;

    private String workShift;

    private Integer deviceState;

    private Float backHeTime;

    private Float liquidTime;

    private Float rackHeRate;

    private String heCheckVal;

    private String cavityPressure;

    private Float checkTime;

    private String lineId;

    private String processId;

    private String flowVersion;

    private String flowCode;

    private BigDecimal temp;

    private BigDecimal humidity;

    private BigDecimal airClean;

    private BigDecimal vacuumAlarm;

    private BigDecimal actualVacuum;

    private BigDecimal preVacuumtime;

    private BigDecimal cavityAlarm;

    private BigDecimal actCavityAlarm;

    private BigDecimal actVacuumtime;

    private BigDecimal leakPress;

    private BigDecimal detectionTime;

    private String heAlarm;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @JSONField(format= "yyyy-MM-dd HH:mm:ss")
    private Date upLoadTime;

    private String remark;

    private String errorCode;

    private static final long serialVersionUID = 1L;
}