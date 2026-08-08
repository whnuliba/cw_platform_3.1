package com.chr.project.square.fms.entity;

import java.io.Serializable;
import java.util.Date;

import com.chr.base.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

/**
 * @author 
 * 设备报警
 */
@Data
public class DeviceAlarm extends BaseEntity implements Serializable {
    private String deviceNo;

    private String deviceId;

    private String alarmCode;

    private String alarmType;

    private String alarmName;

    private static final long serialVersionUID = 1L;
}