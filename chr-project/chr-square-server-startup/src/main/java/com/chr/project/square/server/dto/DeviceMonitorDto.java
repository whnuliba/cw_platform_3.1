package com.chr.project.square.server.dto;

import lombok.Data;

@Data
public class DeviceMonitorDto {
    private String device;
    private String alarm;
    private Integer state;
    private String oee;
}
