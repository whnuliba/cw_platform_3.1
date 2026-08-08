package com.chr.project.square.fms.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @Class wanghao
 * @author: wanghao
 * @Date:2021-12-03 21:41:00 21:41
 * @Version 1.0
 */
@Data
public class ScanCellBarCodeInfo {
    private String cellBarCode;
    private Integer cellState;
    private String cellStateName;
    private String errorCode;
    private String remark;
    @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
    private Date inStation;
    @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
    private Date outStation;
    private String processCode;
    private String processName;
    private String name1;
    private BigDecimal value1;
    private String name2;
    private BigDecimal value2;
}
