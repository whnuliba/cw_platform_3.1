package com.chr.project.square.fms.dto;

import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * ClassName InoutFlowDto
 * Description
 * Create by 王浩
 * Date 2021/9/7 13:34
 */
@Data
public class InoutFlowDto  {
    private String processCode;

    private Date inOutTime;
    /**货架号*/
    private String rackCode;

    private Integer rackType;

    private String trayNo;

    private String deviceNo;

    private Integer IOFlag;

    private List<BindCellDto> cells;

}
