package com.chr.project.square.server.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @author wanghao
 * @date 2021/6/28 10:44
 * VERSION 1.0  出站申请和结果数据
 */
@Data
public class FirstLiquidWeightDto{
    private String cellBarCode;//托盘条码
    private BigDecimal weight;
}
