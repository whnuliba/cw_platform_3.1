package com.chr.project.square.fms.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @Class CellAttrCapDto
 * @author: wanghao
 * @Date:2022/3/15 8:22
 * @Version 1.0
 */
@Data
public class CellAttrCapDto {
    private String cellBarCode;
    private BigDecimal voltage;
    private BigDecimal capacity;
    private String remark;
    private String errorCode;

}
