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
public class DeviceStopDateTime extends BaseEntity implements Serializable  {

    private String deviceNo;

    private String deviceId;

    private String statisticalDay;

    private String statisticalHour;

    private Integer hour;

    private Integer stop;

    private Integer run;

    private Integer planStop;

    private static final long serialVersionUID = 1L;
}