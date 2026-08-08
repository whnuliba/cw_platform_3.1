package com.chr.project.square.fms.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import lombok.Data;

/**
 * @author
 *
 */
@Data
public class CellAttribute implements Serializable {
    private Long id;

    private String cellBarCode;

    private String lotAttr1;

    private String lotAttr2;

    private String lotAttr3;

    private String lotAttr4;

    private String lotAttr5;

    private BigDecimal ocv1;

    private BigDecimal ocv2;

    private BigDecimal ocv3;

    private BigDecimal ocv4;

    private BigDecimal ocv5;

    private BigDecimal ocv6;

    private BigDecimal ocv7;

    private BigDecimal ocv8;

    private BigDecimal ir1;

    private BigDecimal ir2;

    private BigDecimal ir3;

    private BigDecimal ir4;

    private BigDecimal ir5;

    private BigDecimal ir6;

    private BigDecimal ir7;

    private BigDecimal ir8;

    private BigDecimal voltage;

    private BigDecimal capacity;

    private String remark;

    private BigDecimal k1;

    private BigDecimal k2;

    private BigDecimal k3;

    private BigDecimal k4;

    private BigDecimal k5;

    private BigDecimal k6;

    private BigDecimal k7;

    private BigDecimal k8;

    private String errorCode;

    private BigDecimal voltage1;

    private BigDecimal capacity1;

    private BigDecimal voltage3;

    private BigDecimal capacity3;

    private Integer cellState;

    private static final long serialVersionUID = 1L;
}
