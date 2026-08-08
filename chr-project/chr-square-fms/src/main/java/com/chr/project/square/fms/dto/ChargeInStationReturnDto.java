package com.chr.project.square.fms.dto;

import lombok.Data;

import java.util.List;

/**
 * ClassName ChargeInStationReturnDto
 * Description
 * Create by 王浩
 * Date 2021/9/6 13:34
 */
@Data
public class ChargeInStationReturnDto {
    /**流程编码*/
    private String flowCode;
    /**托盘号*/
    private String trayNo;
    /**电池组信息*/
    private List<BindCellDto> cells;
}
