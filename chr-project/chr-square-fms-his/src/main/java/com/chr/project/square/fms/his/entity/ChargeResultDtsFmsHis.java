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
 * VIEW
 */
@Data
public class ChargeResultDtsFmsHis extends HisBaseEntity implements Serializable {

    private String hedId;

    private String flowCode;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @JSONField(format= "yyyy-MM-dd HH:mm:ss")
    private Date startTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @JSONField(format= "yyyy-MM-dd HH:mm:ss")
    private Date stopTime;

    private BigDecimal startCapacity;

    private BigDecimal stopCapacity;

    private BigDecimal startVoltage;

    private BigDecimal stopVoltage;

    private BigDecimal startCurrent;

    private BigDecimal stopCurrent;

    private BigDecimal startEnergy;

    private BigDecimal stopEnergy;

    private BigDecimal temperature;

    private Integer sequence;

    private BigDecimal vacuum;

    private String settingStepName;

    private String settingTime;

    private BigDecimal settingCurrent;

    private BigDecimal settingVoltage;

    private BigDecimal settingEndCurrent;

    private Integer settingCycleFrequency;

    private String settingStartStepName;

    private String settingEndStepName;

    private String actualStepName;

    private String actualTime;

    private BigDecimal actualCurrent;

    private BigDecimal actualVoltage;

    private BigDecimal actualEndCurrent;

    private BigDecimal actualCycleFrequency;

    private String actualStartStepName;

    private String actualEndStepName;

    private static final long serialVersionUID = 1L;
}