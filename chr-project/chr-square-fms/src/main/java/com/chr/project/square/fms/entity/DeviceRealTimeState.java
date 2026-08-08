package com.chr.project.square.fms.entity;

import java.io.Serializable;
import java.util.Date;

import com.chr.base.BaseEntity;
import lombok.Data;

/**
 * @author 
 * 
 */
@Data
public class DeviceRealTimeState extends BaseEntity implements Serializable {

    private String deviceNo;

    private String deviceId;

    private Integer deviceState;

    private String stateCode;

    private static final long serialVersionUID = 1L;
}