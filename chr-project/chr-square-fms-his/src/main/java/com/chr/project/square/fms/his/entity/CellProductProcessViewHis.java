package com.chr.project.square.fms.his.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import com.alibaba.fastjson.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

/**
 * @author 
 * VIEW
 */
@Data
public class CellProductProcessViewHis implements Serializable {
    private String id;

    private String cellBarCode;

    private Integer cellState;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @JSONField(format= "yyyy-MM-dd HH:mm:ss")
    private Date inStation;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @JSONField(format= "yyyy-MM-dd HH:mm:ss")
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

    private String processNameType;

    private String processCode;

    private static final long serialVersionUID = 1L;
}