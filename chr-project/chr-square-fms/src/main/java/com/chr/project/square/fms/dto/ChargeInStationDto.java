package com.chr.project.square.fms.dto;

import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * ClassName ChargeInStaionDto
 * Description
 * Create by 王浩
 * Date 2021/9/6 11:01
 */
@Data
public class ChargeInStationDto {
    /**化成箱子*/
    private String boxCode;
    /**托盘ID*/
    private String trayNo;
    /**设备ID*/
    private String deviceNo;
    /**进站时间*/
    private Date inTime;
    /**是否复测*/
    private Integer retest;
    /**流程ID*/
    private String processCode;
    /**电池信息*/
    private List<BindCellDto> cells;
}
