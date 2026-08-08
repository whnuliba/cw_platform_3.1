package com.chr.project.square.fms.entity;

import java.io.Serializable;
import java.util.Date;

import com.chr.base.BaseEntity;
import lombok.Data;

/**
 * @author 
 * 
 */
@Data
public class CellTest extends BaseEntity implements Serializable {


    private String lotNo;

    private String cellType;

    private String workNo;

    private String workShift;

    private Integer deviceState;

    private Date inStation;

    private Date outStation;

    private String cellBarCode;

    private String workPeople;

    private String deviceCode;

    private Integer cellState;

    private String processName;

    private Integer channelNo;

    private String boxCode;

    private String unit;

    private String pltId;

    private String lineId;

    private Float voltage;

    private Float internalResistance;

    private String deviceNo;

    private String processId;

    private static final long serialVersionUID = 1L;
}