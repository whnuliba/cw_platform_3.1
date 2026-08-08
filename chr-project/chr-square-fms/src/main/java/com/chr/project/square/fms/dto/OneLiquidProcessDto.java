package com.chr.project.square.fms.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.util.Date;
@Data
public class OneLiquidProcessDto {
    private String lotNo;

    private String cellType;

    private String workNo;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date inStation;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date outStation;

    private String cellBarCode;

    private String vacuumBeforeInjection;

    private Float electrolyteContent;

    private Float cellBeforeWeight;

    private Float cellAfterWeight;

    private Float liquidRate;

    private Float holdingTime;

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
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date bTime;//上线开始时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date eTime;//上线结束时间
}
