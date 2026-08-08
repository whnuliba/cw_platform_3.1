package com.chr.project.square.fms.his.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import com.alibaba.fastjson.annotation.JSONField;
import com.chr.base.BaseEntity;
import com.chr.project.square.fms.his.base.HisBaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

/**
 * @author 
 * 
 */
@Data
public class TwoLiquidProcessHis extends HisBaseEntity implements Serializable {

    private BigDecimal electrolyteContent;

    private BigDecimal waterRate;

    private String vacuumBeforeInjection;

    private BigDecimal rackHeRate;

    private BigDecimal liquidTime;

    private BigDecimal cellBeforeWeight;

    private BigDecimal cellAfterWeight;

    private BigDecimal elecRate;

    private String processName;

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

    private BigDecimal liquidRate;

    private BigDecimal holdingTime;

    private String cupNo;

    private Integer cellState;

    private String workPeople;

    private String deviceNo;

    private String bnNo;

    private String workShift;

    private Integer deviceState;

    private BigDecimal backHeTime;

    private String unit;

    private String lineId;

    private String processId;

    private String flowVersion;

    private String flowCode;

    private BigDecimal prodTime;

    private BigDecimal temp;

    private BigDecimal humidity;

    private BigDecimal airClean;

    private String standSta;

    private String liquidSta;

    private BigDecimal vacuum;

    private BigDecimal liquidNozzle;

    private BigDecimal pumpNum;

    private BigDecimal elecStorageTime;

    private BigDecimal pumpSpeed;

    private BigDecimal rollePress;

    private BigDecimal rolleUpLimit;

    private BigDecimal pumpVacuum;

    private String remark;

    private String errorCode;
    private static final long serialVersionUID = 1L;
}