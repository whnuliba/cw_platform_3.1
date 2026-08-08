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
public class LaserWeldFmsHis extends HisBaseEntity implements Serializable {


    private String lotNo;

    private String cellType;

    private String workNo;

    private String workShift;

    private Integer deviceState;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @JSONField(format= "yyyy-MM-dd HH:mm:ss")
    private Date inStation;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @JSONField(format= "yyyy-MM-dd HH:mm:ss")
    private Date outStation;

    private String cellBarCode;

    private String workPeople;

    private String deviceNo;

    private Integer cellState;

    private String processName;

    private String lineId;

    private BigDecimal lcSpeed;

    private BigDecimal lcFrequency;

    private Integer washTime;

    private BigDecimal peakPower;

    private BigDecimal frequency;

    private BigDecimal weldSpeed;

    private BigDecimal defocus;

    private BigDecimal pulseWidth;

    private BigDecimal offsetTop;

    private BigDecimal weldOffset;

    private BigDecimal protFlow;

    private BigDecimal tecStrength;

    private BigDecimal maxPenetration;

    private BigDecimal maxWidth;

    private BigDecimal effectivePenetration;

    private String weldStation;

    private String bnNo;

    private String result;

    private String weldCheck;

    private String flowVersion;

    private String flowCode;

    private BigDecimal laserZAway;

    private BigDecimal laserDefocus;

    private BigDecimal laserPower;

    private BigDecimal protectPress;

    private BigDecimal laserFullPower;

    private BigDecimal laserFullSpeed;

    private BigDecimal laserFullPulseWidth;

    private BigDecimal laserDefocusAmount;

    private BigDecimal laserProtFlow;

    private BigDecimal dustWindSpeed;

    private String remark;

    private String topCover;

    private String jigName;

    private String cleanCcdResult;

    private String nailResult;

    private String weldCcdResult;

    private String errorCode;

    private static final long serialVersionUID = 1L;
}