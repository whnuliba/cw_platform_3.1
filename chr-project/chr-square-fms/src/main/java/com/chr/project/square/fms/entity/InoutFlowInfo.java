package com.chr.project.square.fms.entity;

import java.io.Serializable;
import java.util.Date;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

/**
 * @author 
 * 
 */
@Data
public class InoutFlowInfo implements Serializable {
    @JsonSerialize(using= ToStringSerializer.class)
    private Long id;

    private Date createTime;

    private Integer status;

    private String processId;

    private Date inStationTime;

    private Date outStationTime;
    @JsonSerialize(using= ToStringSerializer.class)
    private Long trayId;
    @JsonSerialize(using= ToStringSerializer.class)
    private Long actId;

    private String rackCode;

    private Integer rackType;

    private String trayNo;

    private static final long serialVersionUID = 1L;
}