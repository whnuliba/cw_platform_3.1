package com.chr.project.square.server.dto;

import com.chr.project.square.fms.dto.BindCellDto;
import lombok.Data;

import java.util.List;

/**
 * ClassName CellBindDto
 * Description
 * Create by 王浩
 * Date 2021/6/30 19:51
 */
@Data
public class CellBindDto {
    private String trayNo;
    private List<BindCellDto> cells;
}
