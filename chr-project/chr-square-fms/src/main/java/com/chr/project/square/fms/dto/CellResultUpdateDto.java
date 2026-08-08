package com.chr.project.square.fms.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 用于变更电芯的常规属性
 */
@Data
public class CellResultUpdateDto {
    private String newProcessId;
    private String oldProcessId;
    private String cellBarCode;
    private BigDecimal k1;
    private BigDecimal capacity;
    private BigDecimal voltage;
    private BigDecimal ir;
    private Integer newCellState;
    private Integer oldCellState;
    private String errorCode;
    private String remark;
    private BigDecimal ocv1;
    private BigDecimal ocv2;
    private BigDecimal ocv3;
    private BigDecimal ir1;
    private BigDecimal ir2;
    private BigDecimal ir3;
    private BigDecimal dcr1;
    private BigDecimal dcrOcv1;
    private BigDecimal secondInjectWeight;
}
