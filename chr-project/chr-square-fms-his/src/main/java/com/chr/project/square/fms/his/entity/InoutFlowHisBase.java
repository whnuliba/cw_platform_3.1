package com.chr.project.square.fms.his.entity;

import com.chr.base.BaseEntity;
import com.chr.project.square.fms.his.base.HisBaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * ClassName InoutFlowHisBase
 * Description
 * Create by 王浩
 * Date 2021/9/7 13:06
 */
@Data
public class InoutFlowHisBase extends HisBaseEntity implements Serializable {
    private String processCode;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date inOutTime;

    private String trayId;

    private String actId;

    private String rackCode;

    private Integer rackType;

    private String trayNo;

    private String deviceNo;

    private Integer IOFlag;

    private Integer channel;

    private String flowVersion;

    private String inId;

    private String cellBarCode;

    private String flowCode;

    private String lineId;

}
