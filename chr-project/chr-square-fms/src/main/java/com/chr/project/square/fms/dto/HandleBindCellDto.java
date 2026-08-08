package com.chr.project.square.fms.dto;

import lombok.Data;

import java.util.List;

/**
 * ClassName HandleBindCellDto
 * Description
 * Create by 王浩
 * Date 2021/9/13 13:39
 */
@Data
public class HandleBindCellDto {
    private String trayNo;
    private String processId;
    private Integer cellState;
    private List<BindCellDto> cells;
}
