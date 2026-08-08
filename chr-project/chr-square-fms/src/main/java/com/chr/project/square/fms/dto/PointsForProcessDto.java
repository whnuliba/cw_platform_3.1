package com.chr.project.square.fms.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;
@Data
public class PointsForProcessDto {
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

    private Long pltId;

    private Long lineId;

    private String beforeId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date bTime;//上线开始时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date eTime;//上线结束时间
}
