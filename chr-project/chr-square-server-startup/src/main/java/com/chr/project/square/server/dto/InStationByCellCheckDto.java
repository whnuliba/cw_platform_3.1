package com.chr.project.square.server.dto;

import lombok.Data;

import java.util.Date;

/**
 * ClassName In
 * Description 通过电芯进行入站校验
 * Create by 王浩
 * Date 2021/7/5 12:40
 */
@Data
public class InStationByCellCheckDto {
    /**流程编码*/
    private String processCode;
    /**电芯条码*/
    private String cellBarCode;
    /**开始时间*/
    private Date startTime;

    private String deviceNo;
}
