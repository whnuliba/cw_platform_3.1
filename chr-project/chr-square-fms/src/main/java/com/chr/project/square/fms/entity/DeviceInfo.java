package com.chr.project.square.fms.entity;

import java.io.Serializable;
import java.util.Date;

import com.alibaba.fastjson.annotation.JSONField;
import com.chr.base.BaseEntity;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * @author 
 * 
 */
@Data
public class DeviceInfo extends BaseEntity implements Serializable {

    private String deviceNo;
    @JsonProperty("IP")
    private String IP;

    private Integer port;

    private Integer protocol;

    private String protocolDesc;

    private String connectionStr;

    private Integer useState;

    private String deviceName;

    private static final long serialVersionUID = 1L;
}