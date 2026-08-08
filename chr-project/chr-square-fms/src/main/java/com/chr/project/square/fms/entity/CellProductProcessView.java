package com.chr.project.square.fms.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

/**
 * @author 
 * VIEW
 */
@Data
public class CellProductProcessView implements Serializable {
    private String id;

    private String cellBarCode;

    private Integer cellState;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date inStation;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date outStation;

    private String workShift;

    private String workPeople;

    private String deviceNo;

    private BigDecimal totalCapacity;

    private BigDecimal endVoltage;

    private BigDecimal OCV;

    private BigDecimal IMP;

    private BigDecimal DCIRValue;

    private String rackHeRate;

    private String processCode;

    private String processNameType;

    private BigDecimal firstInjectWeight;

    private Integer channel;

    private static final long serialVersionUID = 1L;
}