package com.chr.project.square.fms.entity;

import com.chr.base.BaseEntity;
import com.chr.base.BaseLongEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * ClassName InoutFlowBase
 * Description
 * Create by 王浩
 * Date 2021/9/7 13:06
 */
@Data
public class InoutFlowBase extends BaseLongEntity implements Serializable {
    private String processCode;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date inOutTime;
    @JsonSerialize(using= ToStringSerializer.class)
    private Long trayId;
    @JsonSerialize(using= ToStringSerializer.class)
    private Long actId;

    private String rackCode;

    private Integer rackType;

    private String trayNo;

    private String deviceNo;

    private Integer IOFlag;

    private Integer channel;

    private String flowVersion;
    @JsonSerialize(using= ToStringSerializer.class)
    private Long inId;

    private String cellBarCode;

    private String flowCode;
    @JsonSerialize(using= ToStringSerializer.class)
    private Long lineId;

}
