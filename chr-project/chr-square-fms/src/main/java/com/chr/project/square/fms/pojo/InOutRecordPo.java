package com.chr.project.square.fms.pojo;

import lombok.Data;

import java.util.Date;

@Data
public class InOutRecordPo {
    private Long Id;
    private String CellBarCode;
    private String RackCode;
    private Date InOutTime;
    private Long actId;
}
