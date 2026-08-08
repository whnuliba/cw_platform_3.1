package com.chr.project.square.server.dto;

import com.chr.project.square.fms.dto.BindCellDto;
import lombok.Data;

import java.util.List;
@Data
public class InStationByTrayReturnDto {
    private String flowCode;
    private String trayNo;
    private List<BindCellDto> cells;
}
