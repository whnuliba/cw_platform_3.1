package com.chr.project.square.fms.dto.upload;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

@Data
public class UpLoadDeviceRealTimeStateDto {

    private String deviceNo;

    private Integer deviceState;

    private String stateCode;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    protected Date createTime;
}
