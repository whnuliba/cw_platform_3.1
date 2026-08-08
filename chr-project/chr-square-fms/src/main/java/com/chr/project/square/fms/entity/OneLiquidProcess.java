package com.chr.project.square.fms.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import com.chr.base.BaseEntity;
import com.chr.base.BaseLongEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

/**
 * @author 
 * 一次注液工序数据
 */
@Data
public class OneLiquidProcess extends BaseLongEntity implements Serializable {

    private String lotNo;

    private String cellType;

    private String workNo;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date inStation;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date outStation;

    private String cellBarCode;

    private String vacuumBeforeInjection;

    private BigDecimal electrolyteContent;

    private BigDecimal cellBeforeWeight;

    private BigDecimal cellAfterWeight;

    private BigDecimal liquidRate;

    private BigDecimal holdingTime;

    private String processName;

    private String cupNo;

    private Integer cellState;

    private String workPeople;

    private String deviceNo;

    private String bnNo;

    private String workShift;

    private Integer deviceState;

    private String unit;
    @JsonSerialize(using= ToStringSerializer.class)
    private Long lineId;

    private String processId;

    private static final long serialVersionUID = 1L;
}