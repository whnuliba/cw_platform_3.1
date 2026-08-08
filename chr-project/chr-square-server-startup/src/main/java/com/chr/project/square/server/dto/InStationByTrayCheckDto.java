package com.chr.project.square.server.dto;

import com.chr.project.square.fms.dto.BindCellDto;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * ClassName InStationByTrayCheckDto
 * Description
 * Create by 王浩
 * Date 2021/7/5 12:44
 */
@Data
public class InStationByTrayCheckDto {
    private String processCode;
    private String trayNo;
    private Date startTime;
    private String deviceNo;
    private Integer retest;
    private List<BindCellDto> cells;
}
