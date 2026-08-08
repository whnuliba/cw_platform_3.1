package com.chr.project.square.fms.dto;

import com.chr.project.square.fms.entity.TwoLiquidProcess;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;
@Data
public class TwoLiquidProcessDto  extends TwoLiquidProcess {
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date bTime;//上线开始时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date eTime;//上线结束时间

    private String errorCode;
}
