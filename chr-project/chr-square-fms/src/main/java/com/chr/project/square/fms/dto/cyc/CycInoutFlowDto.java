package com.chr.project.square.fms.dto.cyc;

import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * @Class CycInoutFlowDto
 * @author: wanghao
 * @Date:2022/3/15 18:37
 * @Version 1.0
 */
@Data
public class CycInoutFlowDto {
    private String processCode;

    private Date inOutTime;
    /**货架号*/
    private String rackCode;

    private Integer rackType;

    private String trayNo;

    private String deviceNo;

    private Integer IOFlag;

    private int staTime;//静止时长
}
