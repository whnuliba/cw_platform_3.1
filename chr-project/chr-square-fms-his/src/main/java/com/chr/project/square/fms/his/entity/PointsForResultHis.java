package com.chr.project.square.fms.his.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import com.chr.base.BaseEntity;
import com.chr.project.square.fms.his.base.HisBaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

/**
 * @author 
 * 
 */
@Data
public class PointsForResultHis extends HisBaseEntity implements Serializable {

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

    private String actId;

    private String lineId;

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

    private String flowVersion;

    private String remark;

    private String errorCode;
    /**是否复测*/
    private Integer retest;
    private static final long serialVersionUID = 1L;
}