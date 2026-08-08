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
public class CoatingProcessFmsHis extends HisBaseEntity implements Serializable {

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

    private String thickPressure;

    private String unit;

    private BigDecimal thick;

    private BigDecimal width;

    private BigDecimal height1;

    private BigDecimal height2;

    private BigDecimal height3;

    private BigDecimal height4;

    private BigDecimal flatness;

    private String leakageCurrent;

    private String voltage;

    private String current;

    private Float testTime;

    private String lineId;

    private String processId;

    private String flowVersion;

    private String flowCode;

    private String remark;

    private BigDecimal btmBlueWidth;

    private BigDecimal sideBlueWidth;

    private BigDecimal topOffset;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @JSONField(format= "yyyy-MM-dd HH:mm:ss")
    private Date startTime;

    private BigDecimal sizePress;

    private BigDecimal insulationPress;

    private BigDecimal sizeResult;

    private BigDecimal insulationResult;

    private BigDecimal weightResult;

    private BigDecimal weight;

    private String errorCode;

    private BigDecimal width1;

    private BigDecimal width2;

    private BigDecimal width3;

    private BigDecimal width4;

    private static final long serialVersionUID = 1L;
}