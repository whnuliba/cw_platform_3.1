package com.chr.project.square.fms.his.entity;

import java.io.Serializable;
import java.util.Date;

import com.alibaba.fastjson.annotation.JSONField;
import com.chr.project.square.fms.his.base.HisBaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

/**
 * @author 
 * VIEW
 */
@Data
public class OutFlowInfo2FmsHis extends HisBaseEntity implements Serializable {


    private String processCode;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @JSONField(format= "yyyy-MM-dd HH:mm:ss")
    private Date inOutTime;

    private String trayId;

    private String actId;

    private String rackCode;

    private Integer rackType;

    private String trayNo;

    private String deviceNo;

    private Integer IOFlag;

    private String cellBarCode;

    private Integer channel;

    private String flowVersion;

    private String flowCode;

    private String inId;

    private static final long serialVersionUID = 1L;
}