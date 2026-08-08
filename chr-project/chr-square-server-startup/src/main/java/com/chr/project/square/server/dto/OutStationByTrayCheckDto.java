package com.chr.project.square.server.dto;

import com.chr.project.square.fms.dto.BindCellDto;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * ClassName OutStationByTrayCheckDto
 * Description 通过托盘做出站申请
 * Create by 王浩
 * Date 2021/7/5 12:44
 */
@Data
public class OutStationByTrayCheckDto {
    private String trayNo;
    private String processCode;
    private String inStationTime;
    private String outStationTime;
    private List<BindCellDto> cell;
}

