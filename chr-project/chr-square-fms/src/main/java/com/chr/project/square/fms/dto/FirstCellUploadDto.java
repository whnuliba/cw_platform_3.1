package com.chr.project.square.fms.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author wanghao
 * @date 2021/6/29 9:27
 * VERSION 1.0
 */
@Data
public class FirstCellUploadDto {
    private String orderNo;//工单

    private String orderTypeName; //Z001-成品工单、Z002-半成品工单、Z003-返工工单、Z004-改制工单、Z005-试制工单

    private String lotNo;//批次

    private String cellBarCode;//电芯条码

    private String stopProcessNo;//拦截工序

    private int cellState;//电芯状态

    private BigDecimal firstInjectWeight;//一次注液的重量

    private String reason;//备注或拦截原因

    private String lineNo;//产线

    private String cellType;//型号

    private String processCode;//当前工序

    private Integer cellCreateState;//电池手动，自动状态


}
