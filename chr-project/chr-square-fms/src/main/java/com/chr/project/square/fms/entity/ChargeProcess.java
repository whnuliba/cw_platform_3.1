package com.chr.project.square.fms.entity;

import java.io.Serializable;
import java.util.Date;

import com.chr.base.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

/**
 * @author 
 * 
 */
@Data
public class ChargeProcess extends BaseEntity implements Serializable {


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

    private String shepNo;

    private String resetNo;

    private Integer stepStae;

    private Integer protectState;

    private String startVoltage;

    private String stopVoltage;

    private String startCurrent;

    private String stopCurrent;

    private String timeVoltage;

    private String timeCurrent;

    private String stepStopTime;

    private String stopCapacity;

    private String stopEnergy;

    private String startTemperature;

    private String stopTemperature;

    private String startPressure;

    private String stopPressure;

    private String boxCode;

    private String unit;
    @JsonSerialize(using= ToStringSerializer.class)
    private String pltId;
    @JsonSerialize(using= ToStringSerializer.class)
    private String lineId;

    private String beforeId;

    private String processId;

    private String processId2;

    private static final long serialVersionUID = 1L;
}