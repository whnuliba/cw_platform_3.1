package com.chr.project.square.fms.dto;

import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * ClassName PltOutStationCheckDto
 * Description
 * Create by 王浩
 * Date 2021/9/7 16:46
 */
@Data
public class PltOutStationCheckDto {
    private String rackCode;
    private String trayNo;
    private String deviceNo;
    private Date startTime;
    private Date stopTime;
    private Integer retest;
    private String processCode;
    private int time;
    private List<BindCellDto> cells;
}
