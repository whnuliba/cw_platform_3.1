package com.chr.project.square.fms.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

/**
 * @author 
 * 
 */
@Data
public class SupEleResultDts implements Serializable {
    @JsonSerialize(using= ToStringSerializer.class)
    private Long id;
    @JsonSerialize(using= ToStringSerializer.class)
    private Long hedId;

    private String flowCode;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date startTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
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


    /**
     *设定工步
     */
    private Integer settingStepName;
    /**
     *设定时间(min)
     */
    private String settingTime;
    /**
     *设定电流（mA）
     */
    private BigDecimal settingCurrent;
    /**
     *设定电压(mV)
     */
    private BigDecimal settingVoltage;
    /**
     *设定截止电流(mA)
     */
    private BigDecimal settingEndCurrent;
    /**
     *设定循环次数
     */
    private String settingCycleFrequency;
    /**
     *设定起始工步
     */
    private String settingStartStepName;
    /**
     *设定截止工步
     */
    private String settingEndStepName;
    /**
     *实际工步
     */
    private String actualStepName;
    /**
     *实际时间(min)
     */
    private String actualTime;
    /**
     *实际电流（mA）
     */
    private BigDecimal actualCurrent;
    /**
     *实际电压(mV)
     */
    private BigDecimal actualVoltage;
    /**
     *实际截止电流(mA)
     */
    private BigDecimal actualEndCurrent;
    /**
     *实际循环次数
     */
    private Integer actualCycleFrequency;
    /**
     *实际起始工步
     */
    private String actualStartStepName;
    /**
     *实际截止工步
     */
    private String actualEndStepName;

    private static final long serialVersionUID = 1L;
}