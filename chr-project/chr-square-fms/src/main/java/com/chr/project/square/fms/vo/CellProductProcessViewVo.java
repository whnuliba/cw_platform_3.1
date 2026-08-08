package com.chr.project.square.fms.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @author wanghao
 * @date 2021/8/20 12:43
 * VERSION 1.0
 */
@Data
public class CellProductProcessViewVo implements Serializable {
    private String id;

    private String cellBarCode;

    private Integer cellState;

    private BigDecimal val1;

    private BigDecimal val2;

    private BigDecimal firstInjectWeight;

    private Integer channel;

    private String processName;

    private static final long serialVersionUID = 1L;



}
