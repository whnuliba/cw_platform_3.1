package com.chr.project.square.fms.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @Class CellAttrOcvDto
 * @author: wanghao
 * @Date:2022/3/15 8:20
 * @Version 1.0
 */
@Data
public class CellAttrOcvDto {
    private String cellBarCode;
    private BigDecimal ocv;
    private BigDecimal ir;
    private String remark;
    private String errorCode;
    private BigDecimal k;
}
