package com.chr.project.square.fms.entity;

import java.io.Serializable;
import java.util.Date;

import com.chr.base.BaseEntity;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

/**
 * @author 
 * 
 */
@Data
public class PointsForTestProcess extends BaseEntity implements Serializable {

    private String lotNo;

    private String cellType;

    private String workNo;

    private String workShift;

    private Integer deviceState;

    private Date inStation;

    private Date outStation;

    private String cellBarCode;

    private String workPeople;

    private String deviceNo;

    private Integer cellState;

    private String processName;

    private Integer channelNo;

    private Integer protectState;

    private String startVoltage;

    private String stopVoltage;

    private String startCurrent;

    private String stopCurrent;

    private String boxCode;

    private String unit;
    @JsonSerialize(using= ToStringSerializer.class)
    private String pltId;
    @JsonSerialize(using= ToStringSerializer.class)
    private String lineId;

    private String processId;

    private static final long serialVersionUID = 1L;
}